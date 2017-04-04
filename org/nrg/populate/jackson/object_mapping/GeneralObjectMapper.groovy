package org.nrg.populate.jackson.object_mapping

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.MapperFeature
import com.fasterxml.jackson.databind.ObjectMapper
import org.nrg.populate.jackson.deserializers.XnatDeserializationModule
import org.nrg.populate.jackson.serializers.XnatSerializationModule

class GeneralObjectMapper extends ObjectMapper {
    GeneralObjectMapper(boolean strict = true) {
        super()
        if (!strict) {
            configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true)
        }
        registerModule(XnatDeserializationModule.build())
        registerModule(XnatSerializationModule.build())
    }
}
