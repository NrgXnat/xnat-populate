package org.nrg.populate.xnat_objects.experiments

import org.nrg.populate.util.Globals
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_objects.resources.SubjectAssessorResource

import static groovyx.net.http.Method.GET

abstract class SubjectAssessor extends Experiment {

    @Override
    void setResources(Map<String, Map> resourceMaps) {
        resources = YamlUtils.deserializeResources(resourceMaps, SubjectAssessorResource.class)
    }

    String getID() {
        Globals.xnatClient.request(GET) {
            uri.path = "/data/projects/${primaryProject.id}/experiments"
            uri.query = ['columns': 'ID,label', 'format': 'json']
        }.ResultSet.Result.find{ it.label == label }.ID
    }

    static boolean assessorHasResources(String project, String subject, String assessor) {
        Globals.xnatClient.request(GET) {
            uri.path = "/data/projects/${project}/subjects/${subject}/experiments/${assessor}"
            uri.query = ['format' : 'json']
        }.items.children.any { it.field == 'resources/resource' }
    }

}
