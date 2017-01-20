package org.nrg.populate.xnat_managers

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.TextNode
import groovyx.net.http.HTTPBuilder
import org.nrg.populate.Scope
import org.nrg.populate.util.XMLUtils
import org.nrg.populate.util.YamlUtils

import static groovyx.net.http.ContentType.XML
import static groovyx.net.http.Method.*

class ExperimentManager extends XnatObjectManager {
    private final SubjectManager subjectManager
    private final ScanManager scanManager
    private String projectExperimentPath

    public ExperimentManager(HTTPBuilder restClient, Scope scope) {
        super(restClient, scope)
        subjectManager = new SubjectManager(restClient, scope)
        scanManager = new ScanManager(restClient, scope)
    }

    void createExperiments(List<JsonNode> projects) {
        for (JsonNode projectData in projects) {
            scope.setProject(projectData.id)
            if (projectData.has('subjects')) {
                projectExperimentPath = projectData.data_path.asText()
                handleExperiments(projectData.subjects)
            }
        }
    }

    void createSecondarySessions(List<JsonNode> projects) {
        for (JsonNode project in projects) {
            scope.setProject(project.id)
            if (project.has('secondarySubjects')) {
                projectExperimentPath = projectData.data_path.asText()
                handleExperiments(project.secondarySubjects)
            } else {
                println "Project ${project.id} has no secondary subjects requiring sessions. Skipping..."
            }
        }
    }

    void shareSessions(List<JsonNode> projects) {
        for (JsonNode project in projects) {
            scope.setProject(project.id)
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

    void handleExperiments(JsonNode subjectsNode) {
        subjectsNode.fields().each {
            String subjectLabel = it.key
            scope.setSubject(subjectLabel)
            JsonNode subject = it.value

            if (subject.has('sessions')) {
                for (TextNode session in subject.sessions) {
                    uploadSession(session.asText())
                }
            }
            if (subject.has('complexSessions')) {
                for (Map.Entry<String, JsonNode> entry in subject.complexSessions.fields()) {
                    uploadComplexSession(entry)
                }
            }
            if (subject.has('assessors')) {
                for (TextNode assessor in subject.assessors) {
                    uploadAssessor(assessor.asText())
                }
            }
        }
    }

    void createEmptySession(Map.Entry<String, JsonNode> session) {
        restClient.request(PUT) {
            uri.path = "/data/projects/${scope.project}/subjects/${scope.subject}/experiments/${session.key}"
            uri.query = ['xsiType': session.value.xsiType.asText()]

            response.success = { resp ->
                println "Empty session ${session.key} put to project ${scope.project}..."
            }

            response.failure = { resp ->
                println "Could not put session ${session.key} to project ${scope.project} due to ${resp.statusLine}"
            }
        }
    }

    void uploadSession(String session) {
        uploadSession(session, "${projectExperimentPath}/${session}.zip")
    }

    void uploadSession(String session, String sessionPath) {
        String project = scope.getProject()
        restClient.request(POST) { req ->
            File zip = new File(sessionPath)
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

    void uploadComplexSession(Map.Entry<String, JsonNode> entry) {
        String sessionLabel = entry.key
        scope.setSession(sessionLabel)

        if (entry.value.has('src')) {
            if (entry.value.src.asText() == 'empty') {
                createEmptySession(entry)
            } else {
                uploadSession(sessionLabel, entry.value.src.asText() as String)
            }
        } else {
            uploadSession(sessionLabel)
        }

        resourceManager.uploadResources(entry.value)

        if (entry.value.has('scans')) {
            for (Map.Entry<String, JsonNode> scanEntry in entry.value.scans.fields()) {
                scanManager.handleScan(scanEntry.key, scanEntry.value)
            }
        }

        if (entry.value.has('assessors')) {
            for (TextNode assessor in entry.value.assessors) {
                uploadSessionAssessor(assessor.asText())
            }
        }

        runPipelines(entry.value)
    }

    void uploadAssessor(String assessor) {
        uploadAssessor(assessor, "${projectExperimentPath}/${assessor}.xml")
    }

    void uploadAssessor(String assessor, String assessorPath) {
        String xml = XMLUtils.readXML(assessorPath)

        restClient.request(PUT) { req ->
            uri.path = "/data/projects/${scope.project}/subjects/${scope.subject}/experiments/${assessor}"
            send XML, xml

            response.success = { resp, reader ->
                println "Successfully added subject assessor: ${assessor}."
            }

            response.failure = { resp ->
                println "Failed to add subject assessor ${assessor} due to ${resp.statusLine}."
            }
        }
    }

    void uploadSessionAssessor(String assessor) {
        uploadSessionAssessor(assessor, "${projectExperimentPath}/${assessor}.xml")
    }

    void uploadSessionAssessor(String assessor, String assessorPath) {
        String xml = XMLUtils.readXML(assessorPath)

        restClient.request(PUT) { req ->
            uri.path = "/data/projects/${scope.project}/subjects/${scope.subject}/experiments/${scope.session}/assessors/${assessor}"
            send XML, xml

            response.success = { resp, reader ->
                println "Successfully added session assessor: ${assessor}."
            }

            response.failure = { resp ->
                println "Failed to add session assessor ${assessor} due to ${resp.statusLine}."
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

    void runPipelines(JsonNode session) {
        if (!session.has('pipelines')) return

        String subjectID = subjectManager.getCurrentSubjectID()
        String sessionID = getSessionID(scope.project, scope.session)

        for (Map.Entry<String, JsonNode> pipelineEntry in session.pipelines.fields()) {
            restClient.request(POST) {
                uri.path = "/data/projects/${scope.project}/pipelines/${pipelineEntry.key}/experiments/${scope.session}"
                def params = getDefaultPipelineParams(scope.project, subjectID, scope.session, sessionID)
                params.putAll(YamlUtils.jsonToStringMap(pipelineEntry.value))
                uri.query = params

                response.success = { resp ->
                    println "Successfully launched pipeline ${pipelineEntry.key} for session ${scope.session}..."
                }

                response.failure = { resp ->
                    println "Could not launch pipeline ${pipelineEntry.key} for session ${scope.session} due to ${resp.statusLine}"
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
