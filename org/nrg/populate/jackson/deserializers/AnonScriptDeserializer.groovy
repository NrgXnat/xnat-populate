package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.extensions.ScriptExtension
import org.nrg.xnat.pojo.AnonScript

class AnonScriptDeserializer extends CustomDeserializer<AnonScript> {

    @Override
    AnonScript deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        final JsonNode node = p.codec.readTree(p)

        final Map.Entry<String, JsonNode> entry = ++node.fields()
        final AnonScript script = new AnonScript()
        script.extension(new ScriptExtension(script, entry.key, entry.value.asText()))
        script
    }

}
