package org.nrg.populate.tcia

import org.nrg.populate.tcia.filter.TciaDataFilter
import org.nrg.populate.tcia.filter.patient.TciaPatientFilter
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

    List<TciaPatient> readPatients(String collection, List<TciaDataFilter> filters) {
        final List<TciaStudyFilter> studyFilters = CollectionUtils.ofType(filters, TciaStudyFilter)
        final List<TciaSeriesFilter> seriesFilters = CollectionUtils.ofType(filters, TciaSeriesFilter)
        final List<TciaPatient> patients = apiClient.readPatientsInCollection(collection)
        println("List of patients from TCIA collection ${collection} has been read. Found patients: ${patients.size()}")
        final List<TciaSeries> allSeriesInCollection = apiClient.readSeriesInCollection(collection)

        final List<TciaPatientFilter> patientFilters = CollectionUtils.ofType(filters, TciaPatientFilter)
        if (!patientFilters.isEmpty()) {
            println("Filtering list of patients from collection ${collection}...")
            patientFilters.each { filter ->
                filter.filter(patients)
            }
            println("Patient filtering complete for collection ${collection}. Remaining number of patients: ${patients.size()}")
        }

        patients.eachWithIndex { patient, index ->
            final List<TciaStudy> studies = []
            if (TciaMetadataCache.studiesAlreadyCachedFor(collection, patient.patientID)) {
                studies.addAll(TciaMetadataCache.readStudiesFromCache(collection, patient.patientID))
                println("List of studies for ${patient.patientID} has been read from local cache...")
            } else {
                println("Querying TCIA for studies for patient ${patient.patientID}...")
                studies.addAll(apiClient.readStudiesForPatient(collection, patient.patientID))
                TciaMetadataCache.cacheStudies(studies)
            }
            println("Found ${studies.size()} studies. Collection progress: [${index + 1}/${patients.size()}]......")
            studies.each { study ->
                study.setSeries(allSeriesInCollection.findAll { seriesObject ->
                    seriesObject.studyInstanceUID == study.studyInstanceUID
                })
            }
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
            patient.setStudies(studies)
        }
        patients
    }

    void processProjects() {
        tciaProjects().each { project ->
            final TciaSpec tciaSpec = (project.extension as XPopProjectSetupExtension).tciaSpec
            tciaSpec.collections.each { collection ->
                readPatients(collection, tciaSpec.filters).each { patient ->
                    final String xnatSubjectLabel = patient.resolveName(tciaSpec.subjectNaming)
                    final Subject xnatSubject = project.subjects.find { it.label == xnatSubjectLabel } ?: readNewSubject(project, xnatSubjectLabel, patient)
                    project.addSubject(xnatSubject)
                    patient.studies.each { study ->
                        final String xnatSessionLabel = study.resolveName(tciaSpec.sessionNaming)
                        cacheStudyInProject(project, study, xnatSessionLabel)
                        final ImagingSession xnatSession = new ImagingSession(project, xnatSubject, xnatSessionLabel)
                        xnatSubject.addExperiment(xnatSession.extension(new DefaultSessionExtension(xnatSession)) as SubjectAssessor)
                    }
                }
            }
        }
    }

    void cacheStudyInProject(Project project, TciaStudy study, String sessionLabel, LocalDicomMod localDicomMod = null) {
        final Path dataPath = Paths.get(PathUtils.defaultPathForData(project.id))
        dataPath.toFile().mkdirs()
        final File sessionZip = dataPath.resolve("${sessionLabel}.zip").toFile()
        if (!sessionZip.exists()) {
            apiClient.downloadStudyToFile(study.studyInstanceUID, study.series*.seriesInstanceUID, sessionZip, localDicomMod)
        }
    }

    private Subject readNewSubject(Project project, String label, TciaPatient patient) {
        final Subject subject = new Subject(project, label)
        subject.extension(new DefaultSubjectExtension(subject))
        switch (patient.patientSex) {
            case ['M', 'm', 'Male', 'Masculino'] :
                subject.gender = Gender.MALE
                break
            case ['F', 'f', 'Female', 'Feminino'] :
                subject.gender = Gender.FEMALE
                break
        }
        subject.src("TCIA (${patient.collection})")
    }

    private List<Project> tciaProjects() {
        Globals.projects.findAll { (it.extension as XPopProjectSetupExtension).tciaSpec != null }
    }

}
