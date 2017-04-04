package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.populate.util.Globals
import org.nrg.populate.xnat_objects.extensions.ProjectExtension
import org.nrg.populate.xnat_objects.extensions.ResourceExtension
import org.nrg.xnat.pojo.Project
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.experiments.SubjectAssessor

import static groovyx.net.http.Method.GET

abstract class SubjectAssessorExtension<T extends SubjectAssessor> extends ExperimentExtension<SubjectAssessor> {

    SubjectAssessorExtension(T experiment) {
        super(experiment)
    }

    void setAdditionalValues(Project project, Subject subject) {
        experiment.primaryProject = project
        experiment.subject = subject
        experiment.resources.each { resource ->
            resource.setProject(project)
            resource.setSubject(subject)
            resource.setSubjectAssessor(experiment)
            (resource.extension as ResourceExtension).setAdditionalValues((project.extension as ProjectExtension).dataPath)
        }
    }

    String getID() {
        Globals.xnatClient.request(GET) {
            uri.path = "/data/projects/${experiment.primaryProject}/experiments"
            uri.query = ['columns': 'ID,label', 'format': 'json']
        }.ResultSet.Result.find{ it.label == experiment.label }.ID
    }

    static boolean assessorHasResources(String project, String subject, String assessor) {
        Globals.xnatClient.request(GET) {
            uri.path = "/data/projects/${project}/subjects/${subject}/experiments/${assessor}"
            uri.query = ['format' : 'json']
        }.items.children.any { it.field == 'resources/resource' }
    }

}
