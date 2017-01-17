package org.nrg.populate

import groovyx.net.http.HTTPBuilder
import org.nrg.populate.xnat_managers.ProjectManager
import org.nrg.populate.xnat_managers.ScanManager
import org.nrg.populate.xnat_managers.SessionManager
import org.nrg.populate.xnat_managers.SubjectManager

import static groovyx.net.http.ContentType.*
import static groovyx.net.http.Method.*
import com.fasterxml.jackson.databind.*
import com.fasterxml.jackson.databind.node.*
import org.apache.http.entity.FileEntity

class XnatInteraction {
    private JsonNode siteConfig = null
    private final HTTPBuilder restClient
    private final String[] projects
    private String[] allUsers
    private final ObjectMapper om = new ObjectMapper()
    private List fullListofInvestigators
    private final ProjectManager projectManager
    private final SubjectManager subjectManager
    private final SessionManager sessionManager
    private final ScanManager scanManager
    private final Scope scope
    private final boolean skipUserCreation

    XnatInteraction(String username, String password, String url, File data, boolean insecure, String siteYaml, boolean skipUserCreation) {
        restClient = new HTTPBuilder( url )
        if (insecure) restClient.ignoreSSLIssues()
        restClient.auth.basic(username, password)
        restClient.encoder.'application/zip' = this.&encodeZipFile
        restClient.parser.'text/uri-list' = restClient.parser.'text/plain'
        projects = data.readLines()
        scope = new Scope()
        if (siteYaml) siteConfig = YamlUtils.getYamlFromFile(siteYaml)
        projectManager = new ProjectManager(restClient, scope, siteConfig)
        subjectManager = new SubjectManager(restClient, scope)
        sessionManager = new SessionManager(restClient, scope)
        scanManager = new ScanManager(restClient, scope)
        this.skipUserCreation = skipUserCreation
    }

    void initialize() {
        restClient.request(GET) {
            uri.path = '/xapi/siteConfig/initialized'

            response.success = { resp, reader ->
                if (resp.statusLine.statusCode == 200 && reader) {
                    println "XNAT instance has been initialized previously"
                } else {
                    postInit()
                }
            }

            response.failure = { resp ->
                println "Initialization check call failed due to ${resp.statusLine}. Site doesn't seem to be working..."
                System.exit(1)
            }
        }
    }

    void postInit() {
        restClient.request(POST, JSON) {
            uri.path = '/xapi/siteConfig'
            body = ['initialized': true, 'siteUrl': restClient.getUri().toString()]

            response.success = { resp ->
                assert resp.statusLine.statusCode == 200
                println "XNAT site initialized..."
            }

            response.failure = { resp ->
                println "Could not initialize XNAT server due to ${resp.statusLine}..."
                System.exit(2)
            }
        }
    }

    void fresh() {
        println "Deleting existing projects..."
        def request = restClient.request(GET, JSON) { req ->
            uri.path = "/data/projects"
        }
        for (String id in request.ResultSet.Result.ID) {
            if (id in projects) {
                println "Deleting project: ${id}..."
                restClient.request(DELETE) { req ->
                    uri.path = "/data/projects/${id}"
                    uri.query = ['removeFiles': 'true']
                }
            }
        }
    }

    void configureXnat() {
        if (siteConfig == null) return
        if (siteConfig.has('anon')) {
            String scriptContents = YamlUtils.getAnonScript(siteConfig.anon as JsonNode)
            if (!siteConfig.has('siteConfig')) {
                ObjectNode siteSetup = om.createObjectNode()
                ((ObjectNode)siteConfig).set("siteConfig", siteSetup)
            }
            ObjectNode siteSetup = siteConfig.siteConfig
            siteSetup.put("enableSitewideAnonymizationScript", true)
            siteSetup.put("sitewideAnonymizationScript", scriptContents)
        }

        if (siteConfig.has('siteConfig')) {
            restClient.request(POST, JSON) {
                uri.path = '/xapi/siteConfig'
                body = siteConfig.siteConfig.toString()
                response.success = {
                    assert it.statusLine.statusCode == 200
                    println "Properties were successfully posted to /xapi/siteConfig"
                }
                response.failure = {
                    println "Could not post properties to /xapi/siteConfig due to: ${it.statusLine}"
                }
            }
        }

        if (siteConfig.has('pipelines')) {
            for (Map.Entry<String, JsonNode> pipeline in siteConfig.pipelines.fields()) {
                String pipelineName = pipeline.key
                JsonNode pipelineYaml = YamlUtils.getYamlFromFile("pipelines/${pipelineName}.yaml")
                Map bodyContent = ['eventSubmit_doAdd': 'Add', 'pipe:pipelineDetails.path': pipelineYaml.pipeline_path.asText()]
                bodyContent.putAll(YamlUtils.jsonToStringMap(pipeline.value))

                restClient.request(POST) { req ->
                    uri.path = '/app/action/ManagePipeline'
                    send URLENC, bodyContent

                    response.success = { resp, reader ->
                        assert resp.statusLine.getStatusCode() == 200
                        println "Successfully submitted pipeline setup for ${pipelineName}"
                    }

                    response.failure = { resp ->
                        println "Failed to setup pipeline ${pipelineName} due to ${resp.statusLine}."
                    }
                }
            }
        }

        if (siteConfig.has('dataTypes')) {
            for (TextNode datatype in siteConfig.dataTypes) {
                String code = datatype.asText()
                String datatypeYaml = new File('data_types/generic_session.yaml').getText('UTF-8').replace('$lc', "${code.toLowerCase()}").replace('$uc', "${code.toUpperCase()}")

                restClient.request(POST) { req ->
                    uri.path = '/app/action/ElementSecurityWizard'
                    send URLENC, YamlUtils.jsonToStringMap(YamlUtils.getYaml(datatypeYaml))
                }
            }
        }
    }

    void postData() {
        List<JsonNode> projectMetadata = YamlUtils.getProjectYamls()

        createUsers(projectMetadata)
        createInvestigators(projectMetadata)
        projectManager.createProjects(projectMetadata, allUsers)
        subjectManager.createSubjects(projectMetadata)
        sessionManager.createSessions(projectMetadata)
        sessionManager.createSecondarySessions(projectMetadata)
        sessionManager.shareSessions(projectMetadata)
    }

    void createUsers(List<JsonNode> projectMetadata) {
        allUsers = restClient.request(GET, JSON) { req ->
            uri.path = "/xapi/users"
        }
        if (!skipUserCreation) {
            def alreadyExist = [] // users specified that already exist in XNAT
            def requiredUsers = [] // users specified that need to be created
            for (JsonNode project in projectMetadata) {
                if (project.has('users')) {
                    for (user in project.users.path('owners') + project.users.path('members') + project.users.path('collaborators')) {
                        if (!alreadyExist.contains(user.asText()) && !requiredUsers.contains(user.asText())) { // If we haven't already handled this user in another project
                            (allUsers.contains(user.asText()) ? alreadyExist : requiredUsers) << user.asText()
                        }
                    }
                }
            }
            for (user in alreadyExist) {
                println "XNAT user ${user} already exists..."
            }
            for (user in requiredUsers) {
                println "Creating XNAT user ${user}..."
                restClient.request(POST) { req ->
                    uri.path = '/xapi/users'
                    requestContentType = JSON
                    body = ['email': 'xnatselenium@gmail.com', 'username': user, 'password': user, 'enabled': 'true', 'verified': 'true', 'firstName': 'Sample', 'lastName': 'User']
                }
            }
            allUsers = restClient.request(GET, JSON) { req ->
                uri.path = "/xapi/users"
            }
        }
    }

    void createInvestigators(List<JsonNode> projectData) {
        def allInvestigators = restClient.request(GET) { req ->
            uri.path = "/xapi/investigators"
        }

        Set<JsonNode> requiredInvs = [] // investigators specified that need to be created
        for (JsonNode project in projectData) {
            def projectInvs = []
            if (project.has('pi')) {
                projectInvs << project.pi
            }
            if (project.has('investigators')) {
                for (JsonNode inv in project.investigators) {
                    projectInvs << inv
                }
            }

            for (JsonNode inv in projectInvs) {
                if (!listContainsInvestigator(allInvestigators as List, inv)) requiredInvs << inv
            }
        }

        for (investigator in requiredInvs) {
            println "Creating XNAT project investigator ${investigator}..."
            restClient.request(POST, JSON) { req ->
                uri.path = '/xapi/investigators'
                body = investigator.toString()
            }
        }
        fullListofInvestigators = restClient.request(GET, JSON) { req ->
            uri.path = '/xapi/investigators'
        }
    }

    static boolean listContainsInvestigator(List investigators, JsonNode investigator) {
        return investigators.any{it.firstname == investigator.firstname.asText() && it.lastname == investigator.lastname.asText()}
    }

    static FileEntity encodeZipFile(Object data ) throws UnsupportedEncodingException {
        // Taken from http://agileice.blogspot.com/2009/08/groovy-restclient-and-putting-zip-files.html
        if ( data instanceof File ) {
            def entity = new FileEntity( (File) data, "application/zip" );
            entity.setContentType( "application/zip" );
            return entity
        } else {
            throw new IllegalArgumentException(
                    "Don't know how to encode ${data.class.name} as a zip file" );
        }
    }

}