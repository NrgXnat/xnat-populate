package org.nrg.populate.xnat_objects.experiments

import org.nrg.populate.util.Globals
import org.nrg.populate.util.XMLUtils
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_objects.Project
import org.nrg.populate.xnat_objects.Subject
import org.nrg.populate.xnat_objects.resources.SessionAssessorResource

import static groovyx.net.http.ContentType.XML
import static groovyx.net.http.Method.PUT

class SessionAssessor extends Experiment {

    private SubjectAssessor parentExperiment

    SessionAssessor(String label) {
        this.label = label
    }

    @Override
    void setResources(Map<String, Map> resourceMaps) {
        resources = YamlUtils.deserializeResources(resourceMaps, SessionAssessorResource.class)
    }

    void setAdditionalValues(Project project, Subject subject, SubjectAssessor parentExperiment) {
        primaryProject = project
        this.subject = subject
        this.parentExperiment = parentExperiment
        resources.each { resource ->
            resource.setProject(project.id)
            resource.setSubject(subject.label)
            resource.setExperiment(parentExperiment.label)
            resource.setAssessor(label)
            resource.setAdditionalValues(project.dataPath)
        }
    }

    @Override
    void create() {
        upload()
        uploadResources()
    }

    private void upload() {
        final String xml = XMLUtils.readXML("${primaryProject.dataPath}/${label}.xml")

        Globals.xnatClient.request(PUT) {
            uri.path = "/data/projects/${primaryProject.id}/subjects/${subject.label}/experiments/${parentExperiment.label}/assessors/${label}"
            send(XML, xml)

            response.success = {
                println "Successfully uploaded session assessor: ${label}"
            }

            response.failure = { resp ->
                println "Failed to add session assesssor ${label} due to ${resp.statusLine}."
            }
        }
    }

}
