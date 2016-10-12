import groovyx.net.http.HTTPBuilder
import static groovyx.net.http.ContentType.*
import static groovyx.net.http.Method.*
import org.nrg.framework.services.*
import com.fasterxml.jackson.databind.*
import com.fasterxml.jackson.databind.node.*
import org.apache.http.entity.FileEntity

class XnatInteraction {
    private final HTTPBuilder restClient
    private final String[] projects
    private final YamlObjectMapper yamlObjectMapper = new YamlObjectMapper()
    private final ObjectMapper om = new ObjectMapper()
    private List fullListofInvestigators
    private final SubjectManager subjectManager
    private final SessionManager sessionManager

    XnatInteraction(String username, String password, String url, File data) {
        restClient = new HTTPBuilder( url )
        restClient.auth.basic(username, password)
        restClient.encoder.'application/zip' = this.&encodeZipFile
        restClient.parser.'text/uri-list' = restClient.parser.'text/plain'
        projects = data.readLines()
        subjectManager = new SubjectManager(restClient)
        sessionManager = new SessionManager(restClient)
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

    void configureXnat(String siteYaml) {
        JsonNode siteConfig = getYaml(siteYaml)

        if (siteConfig.has('anon')) {
            String scriptContents = getAnonScript(siteConfig.anon as JsonNode)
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
            for (TextNode pipeline in siteConfig.pipelines) {
                String pipelineName = pipeline.asText()
                JsonNode pipelineYaml = getYaml("pipelines/${pipelineName}.yaml")

                restClient.request(POST) { req ->
                    uri.path = '/app/action/ManagePipeline'
                    send URLENC, ['eventSubmit_doAdd': 'Add', 'pipe:pipelineDetails.path': pipelineYaml.pipeline_path]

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
    }

    void postData() {
        List<JsonNode> projectMetadata = []
        for (project in projects) {
            File metadata = new File("data/${project}_metadata.yaml")
            if (metadata.exists()) {
                projectMetadata << getYaml("data/${project}_metadata.yaml");
            } else {
                println("${project} project has no metadata.yaml file. Skipping data...")
            }
        }

        createUsers(projectMetadata)
        createInvestigators(projectMetadata)
        createProjects(projectMetadata)
        subjectManager.createSubjects(projectMetadata)
        sessionManager.createSessions(projectMetadata)
        sessionManager.createSecondarySessions(projectMetadata)
        sessionManager.shareSessions(projectMetadata)
    }

    void createUsers(List<JsonNode> projectMetadata) {
        String[] allUsers = restClient.request(GET, JSON) { req ->
            uri.path = "/xapi/users"
        }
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
    }

    void createInvestigators(List<JsonNode> projectData) {
        def allInvestigators = restClient.request(GET) { req ->
            uri.path = "/xapi/investigators"
        }

        def alreadyExist = [] // investigators specified that already exist in XNAT
        def requiredInvs = [] // investigators specified that need to be created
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
                if (!listContainsInvestigator(alreadyExist, inv) && !listContainsInvestigator(requiredInvs, inv)) { // if we haven't parsed this investigator before (and sorted into needing to be created or not)...
                    (listContainsInvestigator(allInvestigators as List, inv) ? alreadyExist : requiredInvs) << inv // Sort it into a bin (needs to be created or no)
                }
            }
        }
        for (investigator in alreadyExist) {
            println "XNAT project investigator ${investigator} already exists..."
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

    void createProjects(List<JsonNode> projects) {
        for (JsonNode projectData in projects) {
            String id = projectData.id.asText()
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
                    addUserToGroup(user.asText() as String, "${id}_owner")
                }
                for (user in users.path('members')) {
                    addUserToGroup(user.asText() as String, "${id}_member")
                }
                for (user in users.path('collaborators')) {
                    addUserToGroup(user.asText() as String, "${id}_collaborator")
                }
            }

            if (projectData.has('anon')) {
                restClient.request(PUT, TEXT) {
                    uri.path = "/xapi/anonymize/projects/${id}"
                    body = getAnonScript(projectData.anon as JsonNode)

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
                    ObjectNode pipelineConfig = getYaml("pipelines/${pipeline}.yaml") as ObjectNode
                    pipelineConfig.put('project', id)
                    if (pipelineEntry.value instanceof ObjectNode) pipelineConfig.setAll(pipelineEntry.value as ObjectNode) // Allow project to overwrite settings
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

    String getAnonScript(JsonNode anon) {
        String scriptContents = ""
        if (anon.has('file')) scriptContents = new File(anon.file.asText() as String).text
        else if (anon.has('url')) {
            restClient.request(GET, TEXT) {
                uri = anon.url.asText()
                response.success = { resp, reader ->
                    assert resp.statusLine.statusCode == 200
                    println "Anon script found at URL: ${anon.url}"
                    scriptContents = reader.text
                }

                response.failure = { resp ->
                    println "Anon script could not be retrieved from ${anon.url} due to ${resp.statusLine}"
                }
            }
        } else {
            println "Config YAML has 'anon' section, but neither file source nor URL source is specified for script."
        }
        return scriptContents
    }

    JsonNode getYaml(String filePath) {
        yamlObjectMapper.readTree(new File(filePath))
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