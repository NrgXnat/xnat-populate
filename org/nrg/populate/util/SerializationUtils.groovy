package org.nrg.populate.util

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper

class SerializationUtils {

    private static final ObjectMapper om = new ObjectMapper()
    private static final ObjectMapper looseOm = getLooseOm()
    private static final TypeReference<Map<String, Object>> mapTypeRef = new TypeReference<Map<String, Object>>(){}

    static <X> List<X> deserializeMapList(Map<String, Map> map, String insertKeyAs, Class<X> deserializedObjectClass, boolean strict = true) {
        final List<X> objectList = new ArrayList<>()
        if (map != null && !map.isEmpty()) {
            map.each { key, value ->
                value.put(insertKeyAs, key)
                objectList << deserializeObject(value, deserializedObjectClass, strict)
            }
        }
        objectList
    }

    static <X> List<X> deserializeList(List serialized, Class<X> deserializedObjectClass, boolean strict = true) {
        final List<X> objectList = new ArrayList<>()
        serialized.each { object ->
            objectList << deserializeObject(object, deserializedObjectClass, strict)
        }
        objectList
    }

    static <X> X deserializeObject(Object object, Class<X> deserializedObjectClass, boolean strict = true) {
        (strict) ? om.convertValue(object, deserializedObjectClass) : looseOm.convertValue(object, deserializedObjectClass)
    }

    static Map serializeToMap(Object object) {
        final String stringRep = om.writeValueAsString(object)
        om.readValue(stringRep, mapTypeRef)
    }

    private static ObjectMapper getLooseOm() {
        final ObjectMapper loose = new ObjectMapper()
        loose.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        loose
    }
}
