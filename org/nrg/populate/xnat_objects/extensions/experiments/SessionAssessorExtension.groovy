package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.populate.util.Globals
import org.nrg.populate.util.XMLUtils
import org.nrg.populate.xnat_objects.extensions.ProjectExtension
import org.nrg.populate.xnat_objects.extensions.ResourceExtension
import org.nrg.xnat.pojo.Project
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.experiments.ImagingSession
import org.nrg.xnat.pojo.experiments.SessionAssessor

import static groovyx.net.http.ContentType.XML
import static groovyx.net.http.Method.PUT

class SessionAssessorExtension extends ExperimentExtension<SessionAssessor> {

    SessionAssessorExtension(SessionAssessor sessionAssessor) {
        super(sessionAssessor)
    }

    @Override
    void create() {
        upload()
        uploadResources()
    }

    private void upload() {
        final String xml = XMLUtils.readXML("${(experiment.primaryProject.extension as ProjectExtension).dataPath}/${experiment}.xml")

        Globals.xnatClient.request(PUT) {
            uri.path = "/data/projects/${experiment.primaryProject}/subjects/${experiment.subject}/experiments/${experiment.parentSession}/assessors/${experiment}"
            send(XML, xml)

            response.success = {
                println "Successfully uploaded session assessor: ${experiment}"
            }

            response.failure = { resp ->
                println "Failed to add session assesssor ${experiment} due to ${resp.statusLine}."
            }
        }
    }

    void setAdditionalValues(Project project, Subject subject, ImagingSession parentExperiment) {
        experiment.project(project).subject(subject)
        experiment.parentSession(parentExperiment)
        experiment.resources.each { resource ->
            resource.project(project).subject(subject).subjectAssessor(parentExperiment).sessionAssessor(experiment)
            (resource.extension as ResourceExtension).setAdditionalValues((project.extension as ProjectExtension).dataPath)
        }
    }
}
