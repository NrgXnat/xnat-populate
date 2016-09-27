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
    private final YamlObjectMapper yamlObjectMapper = new YamlObjectMapper()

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
                assert ftp.getReplyCode() != 550
                new AntBuilder().unzip(src: "data/${project}.zip", dest: "data")
            }
            ftp.logout()
            ftp.disconnect()
        }
    }

    void fresh() {
        def request = restClient.request(GET, JSON) { req ->
            uri.path = "/data/projects"
        }
        for (String id in request.ResultSet.Result.ID) {
            request = restClient.request(DELETE) { req ->
                uri.path = "/data/projects/${id}"
                uri.query = ['removeFiles': 'true']
            }
        }
    }

    void postData() {
        for (project in projects) {
            File metadata = new File("data/${project}/metadata.yaml")
            if (metadata.exists()) {
                JsonNode projectMetadata = getYaml("data/${project}/metadata.yaml");
                boolean projectCreated = createProject(projectMetadata)
                if (projectCreated) {
                    createSessions(projectMetadata, createSubjects(projectMetadata))
                }
            } else {
                println("${project} project has no metadata.yaml file. Skipping data...")
            }
        }
    }

    boolean createProject(JsonNode projectData) {
        restClient.request(PUT) { req ->
            uri.path = "/data/projects/${projectData.id.asText()}"
            Map params = [:]
            if (projectData.has('title')) params.put('name', projectData.title.asText())
            if (projectData.has('runningTitle')) params.put('secondary_ID', projectData.runningTitle.asText())
            addData(['description', 'keywords', 'accessibility'] as String[], projectData, params)
            uri.query = params
            // TODO: aliases, investigators

            response.success = { resp, reader ->
                println "${projectData.id} project successfully created"
                return true
            }

            response.failure = { resp ->
                println "Failed to create project ${projectData.id} due to ${resp.statusLine}."
                return false
            }
        }
    }

    String[] createSubjects(JsonNode projectData) {
        def subjects = []
        if (projectData.has('subjects')) {
            for (Map.Entry<String, JsonNode> entry in projectData.subjects.fields()) {
                JsonNode subject = entry.value
                restClient.request(PUT) { req ->
                    uri.path = "/data/projects/${projectData.id.asText()}/subjects/${entry.key}"
                    Map params = [:]
                    addData(['gender', 'yob', 'handedness', 'education', 'race', 'ethnicity', 'height', 'weight', 'src'] as String[], subject, params)
                    if (subject.has('gender')) params.put('gender', subject.gender.asText())
                    uri.query = params

                    response.success = { resp, reader ->
                        println "${entry.key} subject successfully created"
                        subjects << entry.key
                    }

                    response.failure = { resp ->
                        println "Failed to create subject ${entry.key} due to ${resp.statusLine}."
                    }
                }
            }
        } else {
            println "${projectData.id} does not have any subjects defined. Skipping..."
        }
        return subjects
    }

    void createSessions(JsonNode projectData, String[] subjects) {
        for (subject in subjects) {
            if (projectData.subjects.path(subject).has('sessions')) {
                for (TextNode session in projectData.subjects.path(subject).sessions) {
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