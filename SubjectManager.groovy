import com.fasterxml.jackson.databind.JsonNode
import groovyx.net.http.HTTPBuilder
import static groovyx.net.http.ContentType.*
import static groovyx.net.http.Method.*

class SubjectManager {
    private final HTTPBuilder restClient

    public SubjectManager(HTTPBuilder restClient) {
        this.restClient = restClient
    }

    void createSubjects(List<JsonNode> projects) {
        for (JsonNode projectData in projects) {
            if (projectData.has('subjects')) {
                for (Map.Entry<String, JsonNode> entry in projectData.subjects.fields()) {
                    JsonNode subject = entry.value
                    restClient.request(PUT) { req ->
                        uri.path = "/data/projects/${projectData.id.asText()}/subjects/${entry.key}"
                        Map params = [:]
                        YamlUtils.addData(['gender', 'yob', 'handedness', 'education', 'race', 'ethnicity', 'height', 'weight', 'src'] as String[], subject, params)
                        uri.query = params

                        response.success = { resp, reader ->
                            println "${entry.key} subject successfully created"
                        }

                        response.failure = { resp ->
                            println "Failed to create subject ${entry.key} due to ${resp.statusLine}."
                        }
                    }

                    if (subject.has('share')) {
                        for (Map.Entry<String, JsonNode> share in subject.share.fields()) {
                            String label = share.value.path('label').asText() ?: entry.key
                            println "Setting share of subject ${entry.key} to project ${share.key} as ${label}..."
                            restClient.request(PUT) { req ->
                                uri.path = "/data/projects/${projectData.id.asText()}/subjects/${entry.key}/projects/${share.key}"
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
}
