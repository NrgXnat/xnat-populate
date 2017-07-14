package org.nrg.populate.xnat_objects.extensions

import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.SerializationUtils
import org.nrg.populate.util.XMLUtils
import org.nrg.populate.xnat_objects.extensions.experiments.ExperimentExtension
import org.nrg.populate.xnat_objects.extensions.experiments.ImagingSessionExtension
import org.nrg.populate.xnat_objects.extensions.experiments.SubjectAssessorExtension
import org.nrg.xnat.Extension
import org.nrg.xnat.pojo.Project
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.experiments.NonimagingAssessor
import org.nrg.xnat.pojo.experiments.SubjectAssessor
import org.nrg.xnat.pojo.resources.SubjectAssessorResource

import static groovyx.net.http.Method.*

class SubjectExtension implements Extension<Subject> {

    Subject subject

    SubjectExtension(Subject subject) {
        setSubject(subject)
        subject.extension(this)
    }

    void setAdditionalValues(Project project) {
        subject.project = project
        if (subject.resources != null) {
            subject.resources.each { resource ->
                resource.setProject(project)
                resource.setSubject(subject)
                (resource.extension as ResourceExtension).setAdditionalValues((project.extension as ProjectExtension).getDataPath())
            }
        }
        subject.experiments.each { experiment ->
            (experiment.extension as SubjectAssessorExtension).setAdditionalValues(project, subject)
        }
    }

    void createSubject() {
        createBasicSubject()
        uploadResources()
        shareSubject()
    }

    void createBasicSubject() {
        Globals.xnatClient.request(PUT) {
            uri.path = "data/projects/${subject.project}/subjects/${subject}"
            uri.query = SerializationUtils.serializeToMap(subject)

            response.success = {
                println "Subject '${subject}' successfully created."
            }

            response.failure = { resp ->
                println "Failed to create subject '${subject}' due to ${resp.statusLine}."
            }
        }
    }

    void uploadResources() {
        subject.resources.each { resource ->
            (resource.extension as ResourceExtension).uploadResources()
        }
    }

    void shareSubject() {
        subject.shares.each { share ->
            (share.extension as ShareExtension).shareSubject(subject)
        }
    }

    String getID() {
        Globals.xnatClient.request(GET) {
            uri.path = "data/projects/${subject.project}/subjects"
            uri.query = ['columns': 'ID,label', 'format': 'json']
        }.ResultSet.Result.find{ it.label == subject.label }.ID
    }

    void extractExperiments() {
        final List experimentResponse = Globals.xnatClient.request(GET) {
            uri.path = "data/projects/${subject.project}/subjects/${subject}/experiments"
            uri.query = ['format' : 'json']
        }.ResultSet.Result

        List<Map> imagingSessions, nonimagingSessions

        (imagingSessions, nonimagingSessions) = experimentResponse.split { it.xsiType.matches('xnat:.+SessionData') }

        final List<SubjectAssessor> nonimagingSessionObjects = SerializationUtils.deserializeList(nonimagingSessions, NonimagingAssessor, Globals.LOOSE_XNAT_REST_READER)
        final List<SubjectAssessor> imagingSessionObjects = []

        subject.experiments.addAll(nonimagingSessionObjects) // to populate via setAdditionalValues

        setAdditionalValues(subject.project)
        extractResourcesFor(nonimagingSessionObjects)

        nonimagingSessionObjects.each { assessor ->
            XMLUtils.extractExperimentXmlFromXnat("data/projects/${subject.project}/subjects/${subject}/experiments/${assessor}", PathUtils.exportDir(subject.project.id).resolve("${assessor}.xml").toFile())
        }

        imagingSessions.each { sessionMap ->
            imagingSessionObjects << ImagingSessionExtension.parseSession(subject.project, subject, sessionMap)
        }

        extractResourcesFor(imagingSessionObjects)

        subject.experiments.addAll(imagingSessionObjects)

        setAdditionalValues(subject.project)

        imagingSessionObjects.each { experiment ->
            (experiment.extension as ImagingSessionExtension).extractAssessors()
        }

    }

    private void extractResourcesFor(List<SubjectAssessor> listOfExperiments) {
        listOfExperiments.each { experiment ->
            final SubjectAssessorResource dummyResource = new SubjectAssessorResource(subject.project, subject, experiment, null)
            new ResourceExtension(dummyResource)
            experiment.setResources((dummyResource.extension as ResourceExtension).extractResources())
        }
    }
}
