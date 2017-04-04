package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.Anonymization

class AnonymizationDeserializer extends CustomDeserializer<Anonymization> {

    @Override
    Anonymization deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        final JsonNode node = p.codec.readTree(p)

        final Map.Entry<String, JsonNode> entry = ++node.fields()
        new Anonymization(entry.key, entry.value.asText())
    }

}
