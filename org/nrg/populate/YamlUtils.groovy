package org.nrg.populate

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import groovyx.net.http.HTTPBuilder
import org.nrg.framework.services.YamlObjectMapper

import static groovyx.net.http.ContentType.TEXT
import static groovyx.net.http.Method.GET

class YamlUtils {
    private static final ObjectMapper om = new ObjectMapper()
    private static final YamlObjectMapper yamlObjectMapper = new YamlObjectMapper()

    static void addData(String[] fields, JsonNode inputYaml, Map inputMap) {
        for (field in fields) {
            if (inputYaml.has(field)) inputMap.put(field, inputYaml.get(field).asText())
        }
    }

    static JsonNode getYaml(String filePath) {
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

}
