package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.extensions.ScriptExtension
import org.nrg.xnat.jackson.deserializers.CustomDeserializer
import org.nrg.xnat.pojo.AnonScript

class XPopAnonScriptDeserializer extends CustomDeserializer<AnonScript> {

    @Override
    AnonScript deserialize(ObjectCodec codec, JsonNode node) throws IOException, JsonProcessingException {
        final Map.Entry<String, JsonNode> entry = ++node.fields()
        final AnonScript script = new AnonScript()
        script.extension(new ScriptExtension(script, entry.key, entry.value.asText()))
        script
    }

}
