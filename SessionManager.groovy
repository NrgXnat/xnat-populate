import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.TextNode
import groovyx.net.http.HTTPBuilder

import static groovyx.net.http.Method.*

class SessionManager {
    private final HTTPBuilder restClient
    private final SubjectManager subjectManager

    public SessionManager(HTTPBuilder restClient) {
        this.restClient = restClient
        subjectManager = new SubjectManager(restClient)
    }

    void createSessions(List<JsonNode> projects) {
        for (JsonNode projectData in projects) {
            if (projectData.has('subjects')) {
                handleSessions(projectData.id.asText(), projectData.subjects)
            }
        }
    }

    void createSecondarySessions(List<JsonNode> projects) {
        for (JsonNode project in projects) {
            if (project.has('secondarySubjects')) {
                handleSessions(project.id.asText(), project.secondarySubjects)
            } else {
                println "Project ${project.id} has no secondary subjects requiring sessions. Skipping..."
            }
        }
    }

    void shareSessions(List<JsonNode> projects) {
        for (JsonNode project in projects) {
            List<Map.Entry<String, JsonNode>> allSubjects = project.path('subjects').fields().findAll{true} + project.path('secondarySubjects').fields.findAll{true}
            if (allSubjects.size() > 0) {
                for (Map.Entry<String, JsonNode> subjectMapEntry in allSubjects) {
                    String label = subjectMapEntry.key
                    JsonNode subject = subjectMapEntry.value
                    if (subject.has('share')) {
                        for (Map.Entry<String, JsonNode> share in subject.share.fields()) {
                            if (share.value.has('shareAllSessions')) {
                                for (TextNode session in subject.sessions) {
                                    shareSession(project.id.asText() as String, label, session.asText() as String, share.key, session.asText() as String)
                                }
                            }
                        }
                    }

                    if (subject.has('complexSessions')) {
                        for (Map.Entry<String, JsonNode> sessionEntry in subject.complexSessions.fields()) {
                            if (sessionEntry.value.has('share')) {
                                for (Map.Entry<String, TextNode> shareEntry in sessionEntry.value.share.fields()) {
                                    shareSession(project.id.asText() as String, label, sessionEntry.key, shareEntry.key, shareEntry.value.asText() as String)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    void handleSessions(String project, JsonNode subjectsNode) {
        subjectsNode.fields().each {
            String subjectLabel = it.key
            JsonNode subject = it.value

            if (subject.has('sessions')) {
                for (TextNode session in subject.sessions) {
                    uploadSession(project, session.asText())
                }
            }
            if (subject.has('complexSessions')) {
                for (Map.Entry<String, JsonNode> entry in subject.complexSessions.fields()) {
                    uploadSession(project, entry.key)
                    runPipelines(project, subjectLabel, entry.key, entry.value)
                }
            }
        }
    }

    void uploadSession(String project, String session) {
        restClient.request(POST) { req ->
            File zip = new File("data/${project}/${session}.zip")
            uri.path = "/data/services/import"
            uri.query = ['dest': '/archive', 'PROJECT_ID': project, 'inbody': 'true']
            send("application/zip", zip)
            response.success = { resp, reader ->
                println "${session} session successfully created"
            }

            response.failure = { resp ->
                println "Failed to create session ${session} due to ${resp.statusLine}."
            }
        }
    }

    void shareSession(String sourceProject, String subject, String session, String destinationProject, String destinationLabel) {
        restClient.request(PUT) { req ->
            uri.path = "/data/projects/${sourceProject}/subjects/${subject}/experiments/${session}/projects/${destinationProject}"
            uri.query = ['event_reason': 'sharing', 'label': destinationLabel]
            response.success = { resp, reader ->
                println "Shared session ${session} from ${sourceProject} to ${destinationProject} as ${destinationLabel}."
            }

            response.failure = { resp, reader ->
                println "Failed to share session ${session} from ${sourceProject} to ${destinationProject} as ${destinationLabel}. Status code ${resp.statusLine}."
            }
        }
    }

    void runPipelines(String project, String subject, String sessionLabel, JsonNode session) {
        if (!session.has('pipelines')) return

        String subjectID = subjectManager.getSubjectID(project, subject)
        String sessionID = getSessionID(project, sessionLabel)

        for (Map.Entry<String, JsonNode> pipelineEntry in session.pipelines.fields()) {
            restClient.request(POST) {
                uri.path = "/data/projects/${project}/pipelines/${pipelineEntry.key}/experiments/${sessionLabel}"
                def params = getDefaultPipelineParams(project, subjectID, sessionLabel, sessionID)
                params.putAll(YamlUtils.jsonToStringMap(pipelineEntry.value))
                uri.query = params

                response.success = { resp ->
                    println "Successfully launched pipeline ${pipelineEntry.key} for session ${sessionLabel}..."
                }

                response.failure = { resp ->
                    println "Could not launch pipeline ${pipelineEntry.key} for session ${sessionLabel} due to ${resp.statusLine}"
                }
            }
        }

    }

    Map getDefaultPipelineParams(String project, String subjectID, String sessionLabel, String sessionID) {
        def params = ['project': project]
        params.put('subject', subjectID)
        params.put('xnat_id', sessionID)
        params.put('sessionId', sessionLabel)
        params
    }

    String getSessionID(String project, String sessionLabel) {
        return restClient.request(GET) {
            uri.path = "/data/projects/${project}/experiments"
            uri.query = ['columns': 'ID,label', 'format': 'json']
        }.ResultSet.Result.find{it.label == sessionLabel}.ID
    }
}
