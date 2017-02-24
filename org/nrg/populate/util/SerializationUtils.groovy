package org.nrg.populate.util

import com.fasterxml.jackson.core.type.TypeReference
import org.nrg.populate.jackson.object_mapping.GeneralObjectMapper

class SerializationUtils {

    private static GeneralObjectMapper om = new GeneralObjectMapper()
    private static GeneralObjectMapper looseOm = new GeneralObjectMapper(false)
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

    static int readInt(Object number) {
        if (Integer.isInstance(number)) {
            return number as int
        } else if (number instanceof String) {
            return (number == '') ? 0 : Integer.parseInt(number.split("\\.")[0])
        }
        throw new ClassCastException("Object is not an int: ${number.class.name}.")
    }

}
