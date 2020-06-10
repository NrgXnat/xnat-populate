package org.nrg.populate.tcia

import org.nrg.populate.tcia.filter.TciaDataFilter
import org.nrg.populate.tcia.filter.series.TciaSeriesFilter
import org.nrg.populate.tcia.filter.study.TciaStudyFilter
import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.xnat_objects.extensions.DefaultSubjectExtension
import org.nrg.populate.xnat_objects.extensions.XPopProjectSetupExtension
import org.nrg.populate.xnat_objects.extensions.experiments.DefaultSessionExtension
import org.nrg.testing.CollectionUtils
import org.nrg.xnat.enums.Gender
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession
import org.nrg.xnat.pogo.experiments.SubjectAssessor

import java.nio.file.Path
import java.nio.file.Paths

class TciaProcessor {

    private TciaApiClient apiClient = new TciaApiClient()

    List<TciaStudy> readStudies(String collection, List<TciaDataFilter> filters) {
        final List<TciaStudy> studies = apiClient.readStudiesInCollection(collection)
        final List<TciaSeries> series = apiClient.readSeriesInCollection(collection)
        studies.each { study ->
            study.setSeries(series.findAll { seriesObject ->
                seriesObject.studyInstanceUID == study.studyInstanceUID
            })
        }

        final List<TciaStudyFilter> studyFilters = CollectionUtils.ofType(filters, TciaStudyFilter)
        final List<TciaSeriesFilter> seriesFilters = CollectionUtils.ofType(filters, TciaSeriesFilter)

        studyFilters.each { filter ->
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

        studies
    }

    void processProjects() {
        tciaProjects().each { project ->
            final TciaSpec tciaSpec = (project.extension as XPopProjectSetupExtension).tciaSpec
            tciaSpec.collections.each { collection ->
                readStudies(collection, tciaSpec.filters).each { study ->
                    final String xnatSubjectLabel = study.resolveName(tciaSpec.subjectNaming)
                    final Subject xnatSubject = project.subjects.find { it.label == xnatSubjectLabel } ?: readNewSubject(project, xnatSubjectLabel, study)
                    project.addSubject(xnatSubject)
                    final String xnatSessionLabel = study.resolveName(tciaSpec.sessionNaming)
                    cacheStudyInProject(project, study, xnatSessionLabel)
                    final ImagingSession xnatSession = new ImagingSession(project, xnatSubject, xnatSessionLabel)
                    xnatSubject.addExperiment(xnatSession.extension(new DefaultSessionExtension(xnatSession)) as SubjectAssessor)
                }
            }
        }
    }

    void cacheStudyInProject(Project project, TciaStudy study, String sessionLabel) {
        final Path dataPath = Paths.get(PathUtils.defaultPathForData(project.id))
        dataPath.toFile().mkdirs()
        final File sessionZip = dataPath.resolve("${sessionLabel}.zip").toFile()
        if (!sessionZip.exists()) {
            apiClient.downloadStudyToFile(study.studyInstanceUID, study.series*.seriesInstanceUID, sessionZip)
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

}
