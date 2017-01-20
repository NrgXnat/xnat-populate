package org.nrg.populate.xnat_managers

import com.fasterxml.jackson.databind.JsonNode
import groovyx.net.http.HTTPBuilder
import org.nrg.populate.Scope
import org.nrg.populate.util.YamlUtils

import static groovyx.net.http.Method.*

class SubjectManager extends XnatObjectManager {

    public SubjectManager(HTTPBuilder restClient, Scope scope) {
        super(restClient, scope)
    }

    void createSubjects(List<JsonNode> projects) {
        for (JsonNode projectData in projects) {
            scope.setProject(projectData.id)
            if (projectData.has('subjects')) {
                for (Map.Entry<String, JsonNode> entry in projectData.subjects.fields()) {
                    JsonNode subject = entry.value
                    String subjectLabel = entry.key
                    scope.setSubject(subjectLabel)
                    restClient.request(PUT) { req ->
                        uri.path = "/data/projects/${projectData.id.asText()}/subjects/${subjectLabel}"
                        Map params = [:]
                        YamlUtils.addData(['gender', 'yob', 'age', 'handedness', 'education', 'race', 'ethnicity', 'height', 'weight', 'src'] as String[], subject, params)
                        if (params.get('gender')) params.put('gender', params.gender.toLowerCase())
                        uri.query = params

                        response.success = { resp, reader ->
                            println "${subjectLabel} subject successfully created"
                        }

                        response.failure = { resp ->
                            println "Failed to create subject ${subjectLabel} due to ${resp.statusLine}."
                        }
                    }

                    resourceManager.uploadResources(subject)

                    if (subject.has('share')) {
                        for (Map.Entry<String, JsonNode> share in subject.share.fields()) {
                            String label = share.value.path('label').asText() ?: subjectLabel
                            println "Setting share of subject ${subjectLabel} to project ${share.key} as ${label}..."
                            restClient.request(PUT) { req ->
                                uri.path = "/data/projects/${projectData.id.asText()}/subjects/${subjectLabel}/projects/${share.key}"
                                uri.query = ['event_reason': 'shared', 'label': "${label}"]
                            }
                        }
                    }
                }
            } else {
                println "${projectData.id} does not have any subjects defined. Skipping..."
            }
        }
    }

    String getSubjectID(String project, String subject) {
        def request = restClient.request(GET) {
            uri.path = "/data/projects/${project}/subjects"
            uri.query = ['columns': 'ID,label', 'format': 'json']
        }
        return request.ResultSet.Result.find{it.label == subject}.ID
    }

    String getCurrentSubjectID() {
        getSubjectID(scope.project, scope.subject)
    }
}
