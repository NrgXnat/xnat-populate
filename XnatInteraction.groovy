import groovyx.net.http.HTTPBuilder
import static groovyx.net.http.ContentType.*
import static groovyx.net.http.Method.*
import org.apache.http.auth.*
import org.nrg.framework.services.*
import com.fasterxml.jackson.databind.*
import com.fasterxml.jackson.databind.node.*
import org.apache.http.entity.FileEntity
import org.apache.commons.net.ftp.*;

class XnatInteraction {
    private final HTTPBuilder restClient
    private final String[] projects
    private final List<JsonNode> createdProjects = []
    private final YamlObjectMapper yamlObjectMapper = new YamlObjectMapper()
    private List fullListofInvestigators

    XnatInteraction(String username, String password, String url, String data) {
        restClient = new HTTPBuilder( url )
        restClient.auth.basic(username, password)
        restClient.encoder.'application/zip' = this.&encodeZipFile
        restClient.parser.'text/uri-list' = restClient.parser.'text/plain'
        projects = new File(data).readLines()
    }

    void downloadData() {
        def requiredData = []
        new File('data').mkdir()
        for (project in projects) {
            if (new File("data/${project}").exists()) {
                println "Data for ${project} has already been downloaded. No need to download it again..."
            } else {
                requiredData << project
            }
        }
        if (requiredData.size() > 0) {
            FTPClient ftp = new FTPClient()
            ftp.connect("ftp.nrg.wustl.edu")
            ftp.login("anonymous", 'xnatselenium@gmail.com')
            assert FTPReply.isPositiveCompletion(ftp.getReplyCode())
            ftp.enterLocalPassiveMode()
            ftp.setFileTransferMode(FTPClient.BLOCK_TRANSFER_MODE)
            ftp.setFileType(FTPClient.BINARY_FILE_TYPE)

            for (project in requiredData) {
                OutputStream output = new FileOutputStream(new File("data/${project}.zip"))
                println "Downloading data for ${project}..."
                ftp.retrieveFile("/pub/data/xnat_populate/${project}.zip", output);
                output.close()
                output = new FileOutputStream(new File("data/${project}_metadata.yaml"))
                println "Downloading metadata YAML for ${project}..."
                ftp.retrieveFile("/pub/data/xnat_populate/${project}_metadata.yaml", output);
                output.close()
                assert ftp.getReplyCode() != 550
                new AntBuilder().unzip(src: "data/${project}.zip", dest: "data")
            }
            ftp.logout()
            ftp.disconnect()
        }
    }

    void fresh() {
        println "Deleting existing projects..."
        def request = restClient.request(GET, JSON) { req ->
            uri.path = "/data/projects"
        }
        for (String id in request.ResultSet.Result.ID) {
            println "Deleting project: ${id}..."
            restClient.request(DELETE) { req ->
                uri.path = "/data/projects/${id}"
                uri.query = ['removeFiles': 'true']
            }
        }
    }

    void postData() {
        def projectMetadata = []
        for (project in projects) {
            File metadata = new File("data/${project}_metadata.yaml")
            if (metadata.exists()) {
                projectMetadata << getYaml("data/${project}_metadata.yaml");
            } else {
                println("${project} project has no metadata.yaml file. Skipping data...")
            }
        }

        createUsers(projectMetadata as JsonNode[])
        createInvestigators(projectMetadata as JsonNode[])

        for (JsonNode project in projectMetadata) {
            if(createProject(project)) {
                createdProjects << project
            }
        }

        for (JsonNode project in createdProjects) {
            createSubjects(project)
            createSessions(project)
        }
    }

    void createUsers(JsonNode[] projectMetadata) {
        String[] allUsers = restClient.request(GET, JSON) { req ->
            uri.path = "/xapi/users"
        }
        def alreadyExist = [] // users specified that already exist in XNAT
        def requiredUsers = [] // users specified that need to be created
        for (JsonNode project in projectMetadata) {
            if (project.has('users')) {
                for (user in project.users.path('owners') + project.users.path('members') + project.users.path('collaborators')) {
                    if (!alreadyExist.contains(user) && !requiredUsers.contains(user)) { // If we haven't already handled this user in another project
                        (allUsers.contains(user) ? alreadyExist : requiredUsers) << user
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
                body = ['email': 'xnatselenium@gmail.com', 'username': user.asText(), 'password': user.asText(), 'enabled': 'true', 'verified': 'true', 'firstName': 'Sample', 'lastName': 'User']
            }
        }
    }

    void createInvestigators(JsonNode[] projectData) {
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
                if (!listContainsInvestigator(alreadyExist, inv) && !listContainsInvestigator(requiredInvs, inv)) {
                    (listContainsInvestigator(allInvestigators as List, inv) ? alreadyExist : requiredInvs) << inv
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

    boolean listContainsInvestigator(List investigators, JsonNode investigator) {
        return investigators.any{it.firstname == investigator.firstname.asText() && it.lastname == investigator.lastname.asText()}
    }

    boolean createProject(JsonNode projectData) {
        restClient.request(PUT) { req ->
            uri.path = "/data/projects/${projectData.id.asText()}"
            Map params = [:]
            if (projectData.has('title')) params.put('name', projectData.title.asText())
            if (projectData.has('runningTitle')) params.put('secondary_ID', projectData.runningTitle.asText())
            addData(['description', 'keywords', 'accessibility'] as String[], projectData, params)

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
                println "${projectData.id} project successfully created"
                return true
            }

            response.failure = { resp ->
                println "Failed to create project ${projectData.id} due to ${resp.statusLine}."
                return false
            }
        }

        if (projectData.has('users')) {
            JsonNode users = projectData.users
            for (user in users.path('owners')) {
                addUserToGroup(user.asText() as String, "${projectData.id.asText()}_owner")
            }
            for (user in users.path('members')) {
                addUserToGroup(user.asText() as String, "${projectData.id.asText()}_member")
            }
            for (user in users.path('collaborators')) {
                addUserToGroup(user.asText() as String, "${projectData.id.asText()}_collaborator")
            }
        }
        return true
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

    void createSubjects(JsonNode projectData) {
        if (projectData.has('subjects')) {
            for (Map.Entry<String, JsonNode> entry in projectData.subjects.fields()) {
                JsonNode subject = entry.value
                restClient.request(PUT) { req ->
                    uri.path = "/data/projects/${projectData.id.asText()}/subjects/${entry.key}"
                    Map params = [:]
                    addData(['gender', 'yob', 'handedness', 'education', 'race', 'ethnicity', 'height', 'weight', 'src'] as String[], subject, params)
                    uri.query = params

                    response.success = { resp, reader ->
                        println "${entry.key} subject successfully created"
                    }

                    response.failure = { resp ->
                        println "Failed to create subject ${entry.key} due to ${resp.statusLine}."
                    }
                }

                if (subject.has('share')) {
                    for (Map.Entry<String, TextNode> share in subject.share.fields()) {
                        println "Setting share of subject ${entry.key} to project ${share.key} as ${share.value.asText()}..."
                        restClient.request(PUT) { req ->
                            uri.path = "/data/projects/${projectData.id.asText()}/subjects/${entry.key}/projects/${share.key}"
                            uri.query = ['event_reason': 'shared', 'label': "${share.value.asText()}"]
                        }
                    }
                }
            }
        } else {
            println "${projectData.id} does not have any subjects defined. Skipping..."
        }
    }

    void createSessions(JsonNode projectData) {
        for (subject in projectData.subjects) {
            if (subject.has('sessions')) {
                for (TextNode session in subject.sessions) {
                    String sessionName = session.asText()
                    restClient.request(POST) { req ->
                        File zip = new File("data/${projectData.id.asText()}/${sessionName}.zip")
                        uri.path = "/data/services/import"
                        uri.query = ['dest': '/archive', 'PROJECT_ID': projectData.id.asText(), 'inbody': 'true']
                        send("application/zip", zip)
                        response.success = { resp, reader ->
                            println "${sessionName} session successfully created"
                        }

                        response.failure = { resp ->
                            println "Failed to create session ${sessionName} due to ${resp.statusLine}."
                        }
                    }
                }
            } else {
                println "${subject} subject has no sessions associated. Skipping..."
            }
        }
    }

    JsonNode getYaml(String filePath) {
        yamlObjectMapper.readTree(new File(filePath))
    }

    void addData(String[] fields, JsonNode inputYaml, Map inputMap) {
        for (field in fields) {
            if (inputYaml.has(field)) inputMap.put(field, inputYaml.get(field).asText())
        }
    }

    FileEntity encodeZipFile( Object data ) throws UnsupportedEncodingException {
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