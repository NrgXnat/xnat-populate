import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper

class YamlUtils {
    private static final ObjectMapper om = new ObjectMapper()

    static void addData(String[] fields, JsonNode inputYaml, Map inputMap) {
        for (field in fields) {
            if (inputYaml.has(field)) inputMap.put(field, inputYaml.get(field).asText())
        }
    }

    static Map<String, String> jsonToStringMap(JsonNode jsonNode) {
        jsonToMap(jsonNode) as Map<String, String>
    }

    static Map<String, Object> jsonToMap(JsonNode jsonNode) {
        TypeReference<HashMap<String, Object>> typeRef = new TypeReference<HashMap<String, Object>>() {}
        om.readValue(jsonNode.toString(), typeRef)
    }
}
