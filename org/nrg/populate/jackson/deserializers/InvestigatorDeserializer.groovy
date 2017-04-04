package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.extensions.InvestigatorExtension
import org.nrg.xnat.pojo.Investigator

class InvestigatorDeserializer extends CustomDeserializer<Investigator> {

    @Override
    Investigator deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        final JsonNode node = p.codec.readTree(p)
        final Investigator investigator = new Investigator()
        final InvestigatorExtension extension = new InvestigatorExtension(investigator)

        setStringIfNonnull(node, 'title', investigator.&setTitle)
        setStringIfNonnull(node, 'firstname', investigator.&setFirstname)
        setStringIfNonnull(node, 'lastname', investigator.&setLastname)
        setStringIfNonnull(node, 'xnatInvestigatordataId', extension.&setId)

        investigator
    }
}
