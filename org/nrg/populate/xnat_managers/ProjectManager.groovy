package org.nrg.populate.xnat_managers

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.ObjectNode
import groovyx.net.http.HTTPBuilder
import org.nrg.populate.PathUtils
import org.nrg.populate.Scope
import org.nrg.populate.YamlUtils

import static groovyx.net.http.ContentType.*
import static groovyx.net.http.Method.*

class ProjectManager extends XnatObjectManager {

    private List fullListofInvestigators
    private JsonNode siteConfig

    public ProjectManager(HTTPBuilder restClient, Scope scope, JsonNode siteConfig) {
        super(restClient, scope)
        this.siteConfig = siteConfig
    }

    void createProjects(List<JsonNode> projects, String[] allUsers) {
        fullListofInvestigators = restClient.request(GET, JSON) { req ->
            uri.path = '/xapi/investigators'
        } as List

        for (JsonNode projectData in projects) {
            String id = projectData.id.asText()
            scope.setProject(projectData.id)
            restClient.request(PUT) { req ->
                uri.path = "/data/projects/${id}"
                Map params = [:]
                if (projectData.has('title')) params.put('name', projectData.title.asText())
                if (projectData.has('runningTitle')) params.put('secondary_ID', projectData.runningTitle.asText())
                YamlUtils.addData(['description', 'keywords', 'accessibility'] as String[], projectData, params)

                if (projectData.has('pi')) {
                    params.put('xnat:projectData/pi_xnat_investigatordata_id', getInvestigatorId(projectData.pi as JsonNode))
                }

                if (projectData.has('investigators')) {
                    def invs = projectData.investigators
                    for (int i in 1..invs.size()) {
                        params.put("xnat:projectData/investigators/investigator[${i}]/xnat_investigatordata_id", getInvestigatorId(invs.get(i - 1) as JsonNode))
                    }
                }
                uri.query = params

                response.success = { resp, reader ->
                    println "${id} project successfully created"
                }

                response.failure = { resp ->
                    println "Failed to create project ${id} due to ${resp.statusLine}."
                }
            }

            if (projectData.has('users')) {
                JsonNode users = projectData.users
                for (user in users.path('owners')) {
                    String owner = user.asText()
                    if (allUsers.contains(owner)) {
                        addUserToGroup(owner, "${id}_owner")
                    } else {
                        println "User ${owner} was specified to be added to project ${id}, but the user does not exist and the secure-users setting is enabled. Skipping user..."
                    }
                }
                for (user in users.path('members')) {
                    String member = user.asText()
                    if (allUsers.contains(member)) {
                        addUserToGroup(member, "${id}_member")
                    } else {
                        println "User ${member} was specified to be added to project ${id}, but the user does not exist and the secure-users setting is enabled. Skipping user..."
                    }
                }
                for (user in users.path('collaborators')) {
                    String collaborator = user.asText()
                    if (allUsers.contains(collaborator)) {
                        addUserToGroup(collaborator, "${id}_collaborator")
                    } else {
                        println "User ${collaborator} was specified to be added to project ${id}, but the user does not exist and the secure-users setting is enabled. Skipping user..."
                    }
                }
            }

            if (projectData.has('anon')) {
                restClient.request(PUT, TEXT) {
                    uri.path = "/xapi/anonymize/projects/${id}"
                    body = YamlUtils.getAnonScript(projectData.anon as JsonNode)

                    response.success = { resp ->
                        assert resp.statusLine.statusCode == 200
                        println "PUT anonymization script to project ${id}..."
                    }

                    response.failure = { resp ->
                        println "Couldn't PUT anonymization script to project ${id} due to ${resp.statusLine}"
                    }
                }

                restClient.request(PUT) {
                    uri.path = "/xapi/anonymize/projects/${id}/enabled"
                    uri.query = ['enable': 'true']
                    send(JSON, "") // It wants JSON but returns text

                    response.success = { resp ->
                        assert resp.statusLine.statusCode == 200
                        println "Enabled anonymization script on project ${id}..."
                    }

                    response.failure = { resp ->
                        println "Couldn't enable anonymization script on project ${id} due to ${resp.statusLine}"
                    }
                }
            }

            if (projectData.has('pipelines')) {
                for (Map.Entry<String, JsonNode> pipelineEntry in projectData.pipelines.fields()) {
                    String pipeline = pipelineEntry.key
                    ObjectNode pipelineConfig = YamlUtils.getYaml("pipelines/${pipeline}.yaml") as ObjectNode
                    pipelineConfig.put('project', id)
                    if (pipelineEntry.value instanceof ObjectNode) pipelineConfig.setAll(pipelineEntry.value as ObjectNode) // Allow project to overwrite settings
                    if (siteConfig != null) {
                        if (siteConfig.path('pipelines').path(pipeline).has('pipe:pipelineDetails.path')) {
                            String path = siteConfig.pipelines.path(pipeline).path('pipe:pipelineDetails.path').asText()
                            pipelineConfig.put('arc:project_descendant_pipeline.location', path)
                            pipelineConfig.put('pipeline_path', path)
                        }
                    }
                    restClient.request(POST) {
                        uri.path = '/app/action/ManagePipeline'
                        uri.query = YamlUtils.jsonToStringMap(pipelineConfig)

                        response.success = { resp ->
                            println "Pipeline ${pipeline} added to project ${id}..."
                        }

                        response.failure = { resp ->
                            println "Pipeline ${pipeline} could not be added to project ${id} due to ${resp.statusLine}..."
                        }
                    }
                }
            }

            resourceManager.uploadResources(projectData)
        }
    }

    int getInvestigatorId(JsonNode investigator) {
        def inv = fullListofInvestigators.find{it.firstname == investigator.firstname.asText() && it.lastname == investigator.lastname.asText()}
        return inv.xnatInvestigatordataId
    }

    void addUserToGroup(String user, String group) {
        restClient.request(PUT) { req ->
            uri.path = "/xapi/users/${user}/groups/${group}"
        }
    }
}
