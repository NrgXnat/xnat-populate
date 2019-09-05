package org.nrg.populate.tcia

import com.jayway.restassured.RestAssured
import com.jayway.restassured.response.Response
import org.apache.commons.codec.digest.DigestUtils
import org.nrg.populate.tcia.filter.series.TciaSeriesFilter
import org.nrg.populate.tcia.filter.study.TciaSeriesDependentStudyFilter
import org.nrg.populate.tcia.filter.study.TciaSeriesIndependentStudyFilter
import org.nrg.populate.util.ConsoleUtils
import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_objects.extensions.DefaultSubjectExtension
import org.nrg.populate.xnat_objects.extensions.XPopProjectSetupExtension
import org.nrg.populate.xnat_objects.extensions.experiments.DefaultSessionExtension
import org.nrg.populate.xnat_objects.extensions.experiments.export.SimpleSessionExtension
import org.nrg.testing.HttpUtils
import org.nrg.xnat.enums.Gender
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession
import org.nrg.xnat.pogo.experiments.SubjectAssessor

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

class TciaProcessor {

    String apiKey

    TciaProcessor(String key) {
        apiKey = key
    }

    void processProjects() {
        if (tciaProjects().size() > 0 && apiKey == null) {
            ConsoleUtils.warn("Projects ${tciaProjects()} require TCIA API access for their data, but no API key was provided. These projects will be filtered out. Retry uploading these projects while passing a valid TCIA API key with the -t parameter.")
            Globals.projects.removeAll(tciaProjects())
            return
        }

        tciaProjects().each { project ->
            final TciaSpec tciaSpec = (project.extension as XPopProjectSetupExtension).tciaSpec

            final Path dataPath = Paths.get(PathUtils.defaultPathForData(project.getId()))
            dataPath.toFile().mkdirs()

            final List<TciaStudy> studies = tciaSpec.collections.collect { collection ->
                queryEndpoint('getPatientStudy', ['format' : 'json', 'Collection' : collection]).then().assertThat().statusCode(200).and().extract().response().as(TciaStudy[].class)
            }.flatten() as List<TciaStudy>

            final List<TciaSeriesDependentStudyFilter> seriesDependentStudyFilters = tciaSpec.filters.findAll { it instanceof TciaSeriesDependentStudyFilter } as List<TciaSeriesDependentStudyFilter>
            final List<TciaSeriesIndependentStudyFilter> seriesIndependentStudyFilters = tciaSpec.filters.findAll { it instanceof TciaSeriesIndependentStudyFilter } as List<TciaSeriesIndependentStudyFilter>
            final List<TciaSeriesFilter> seriesFilters = tciaSpec.filters.findAll { it instanceof TciaSeriesFilter } as List<TciaSeriesFilter>

            seriesIndependentStudyFilters.each { filter -> // avoid unnecessary REST calls to get list of series for the studies that are filtered out before they could even get that far in the process
                filter.filter(studies)
            }

            seriesDependentStudyFilters.each { filter ->
                filter.partialFilter(this, studies)
            }

            studies.eachWithIndex { study, index ->
                println("Querying TCIA for series list for study ${study.studyInstanceUID} (${index + 1}/${studies.size()})...")
                study.setSeries(
                        queryEndpoint('getSeries', ['format' : 'json', 'StudyInstanceUID' : study.studyInstanceUID]).then().assertThat().statusCode(200).and().extract().response().as(TciaSeries[].class) as List<TciaSeries>
                )
            }

            seriesDependentStudyFilters.each { filter ->
                filter.filter(studies)
            }

            studies.each { study ->
                seriesFilters.each { filter ->
                    filter.filter(study.series)
                }
            }

            studies.removeIf { study ->
                study.series.isEmpty()
            }

            studies.each { study ->
                final String xnatSubjectLabel = tciaSpec.subjectNaming.replace('$patientName', study.patientName).replace('$patientID', study.patientID)
                final Subject xnatSubject = project.subjects.find { it.label == xnatSubjectLabel } ?: readNewSubject(project, xnatSubjectLabel, study)
                project.addSubject(xnatSubject)

                final String xnatSessionLabel = tciaSpec.sessionNaming.replace('$patientName', study.patientName).replace('$patientID', study.patientID).replace('$hashStudyInstanceUID', new BigInteger(1, DigestUtils.md5(study.studyInstanceUID)).toString(Character.MAX_RADIX))
                final Path sessionZip = dataPath.resolve("${xnatSessionLabel}.zip")
                if (!sessionZip.toFile().exists()) {
                    final Path sessionDir = Files.createTempDirectory(xnatSessionLabel)
                    study.series.each { series ->
                        final Path zip = Files.createTempFile(sessionDir, series.seriesInstanceUID, '.zip')
                        final Response response = queryEndpoint('getImage', ['SeriesInstanceUID' : series.seriesInstanceUID])
                        HttpUtils.saveBinaryResponseToFile(response, zip.toFile())
                    }
                    Globals.antBuilder.zip(basedir: sessionDir, destfile: sessionZip)
                }
                final ImagingSession xnatSession = new ImagingSession(project, xnatSubject, xnatSessionLabel)
                xnatSubject.addExperiment(xnatSession.extension(new DefaultSessionExtension(xnatSession)) as SubjectAssessor)
            }
        }
    }

    void cacheMetadata() {
        tciaProjects().each { project ->
            new File('export').mkdirs()
            final File metadata = new File("export/${project.id}_metadata.yaml")
            if (metadata.exists()) {
                metadata.delete()
            }
            project.subjects.each { subject ->
                subject.sessions.each { session ->
                    session.extension(new SimpleSessionExtension())
                }
            }
            project.setProjectResources([])
            YamlUtils.writeToFile(new File("export/${project.id}_metadata.yaml"), project)
        }
    }

    private Subject readNewSubject(Project project, String label, TciaStudy study) {
        final Subject subject = new Subject(project, label)
        subject.extension(new DefaultSubjectExtension(subject))
        switch (study.patientSex) {
            case ['M', 'm', 'Male', 'Masculino'] :
                subject.gender = Gender.MALE
                break
            case ['F', 'f', 'Female', 'Feminino'] :
                subject.gender = Gender.FEMALE
                break
        }
        subject.src("TCIA (${study.collection})")
    }

    private List<Project> tciaProjects() {
        Globals.projects.findAll { (it.extension as XPopProjectSetupExtension).tciaSpec != null }
    }

    Response queryEndpoint(String endpoint, Map<String, ?> queryParams) {
        RestAssured.given().queryParams(queryParams).queryParam('api_key', apiKey).get("https://services.cancerimagingarchive.net/services/v3/TCIA/query/${endpoint}")
    }

}
