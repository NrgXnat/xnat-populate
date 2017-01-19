package org.nrg.populate

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import groovyx.net.http.HTTPBuilder
import org.nrg.framework.services.YamlObjectMapper
import java.nio.file.Files

import static groovyx.net.http.Method.GET

class YamlUtils {
    private static final ObjectMapper om = new ObjectMapper()
    private static final YamlObjectMapper yamlObjectMapper = new YamlObjectMapper()
    private static List<JsonNode> projectMetadata = []

    static void addData(String[] fields, JsonNode inputYaml, Map inputMap) {
        for (field in fields) {
            if (inputYaml.has(field)) inputMap.put(field, inputYaml.get(field).asText())
        }
    }

    static JsonNode getYaml(String yaml) {
        yamlObjectMapper.readTree(yaml.replace('\r', ''))
    }

    static JsonNode getYamlFromFile(String filePath) {
        yamlObjectMapper.readTree(new File(filePath))
    }

    static Map<String, String> jsonToStringMap(JsonNode jsonNode) {
        jsonToMap(jsonNode) as Map<String, String>
    }

    static Map<String, Object> jsonToMap(JsonNode jsonNode) {
        TypeReference<HashMap<String, Object>> typeRef = new TypeReference<HashMap<String, Object>>() {}
        if (jsonNode.toString().length() <= 2) return [:]
        om.readValue(jsonNode.toString(), typeRef)
    }

    static String getAnonScript(JsonNode anon) {
        String scriptContents = ""
        if (anon.has('file')) scriptContents = new File(anon.file.asText() as String).text
        else if (anon.has('url')) {
            new HTTPBuilder(anon.url.asText()).request(GET) { req ->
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

    static void setProjectYamls(List<String> projects) {
        for (project in projects) {
            File metadata = new File(PathUtils.defaultYamlPath(project))
            if (metadata.exists()) {
                projectMetadata << getYamlFromFile(PathUtils.defaultYamlPath(project));
            } else {
                println "${project} project has no metadata.yaml file. Skipping data..."
            }
        }
    }

    static List<JsonNode> getProjectYamls() {
        projectMetadata
    }

    // Returns true iff data folder is found or it is not required (src empty)
    static boolean findDataFolder(JsonNode project) {
        String projectId = project.id.asText()
        ObjectNode projectNode = (ObjectNode)project

        if (new File(PathUtils.defaultDataPath(projectId)).exists()) {
            projectNode.put('data_path', PathUtils.defaultDataPath(projectId))
        } else {
            if (project.has('src')) {
                String src = project.src.asText()
                if ('empty'.equals(src)) {
                    projectNode.put('data_path', 'empty')
                } else if (new File(src).exists() && new File(src).isDirectory()) {
                    projectNode.put('data_path', src)
                }
            }
        }
        return projectNode.has('data_path')
    }

    // Returns true iff data zip found
    static boolean findDataZip(JsonNode project) {
        String projectId = project.id.asText()
        ObjectNode projectNode = (ObjectNode)project

        if (new File(PathUtils.defaultDataZip(projectId)).exists()) {
            projectNode.put('data_path', PathUtils.defaultDataZip(projectId))
        } else if (project.has('src')) {
            String src = project.src.asText()
            if (new File(src).exists()) {
                projectNode.put('data_path', src)
            } else {
                println "WARNING: project src specified, but project data could not be found at the path: ${src}"
            }
        }
        return projectNode.has('data_path')
    }

    static String formDataToYaml(String formData) {
        String yaml = ''
        String[] pairs = formData.split('&')
        for (String pair in pairs) {
            String[] splitPair = pair.split('=')
            String parameter = URLDecoder.decode(splitPair[0], 'UTF-8').replace("'", "\\'")
            String value = (splitPair.length > 1) ? URLDecoder.decode(pair.split('=')[1], 'UTF-8').replace("'", "\\'") : ''
            yaml += "'${parameter}' : '${value}'\n"
        }
        yaml
    }

}
