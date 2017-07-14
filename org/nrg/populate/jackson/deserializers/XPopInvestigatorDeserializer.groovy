package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.extensions.InvestigatorExtension
import org.nrg.xnat.jackson.deserializers.InvestigatorDeserializer
import org.nrg.xnat.pojo.Investigator

class XPopInvestigatorDeserializer extends InvestigatorDeserializer {

    @Override
    Investigator deserialize(ObjectCodec codec, JsonNode node) throws IOException, JsonProcessingException {
        final Investigator investigator = super.deserialize(codec, node)
        final InvestigatorExtension extension = new InvestigatorExtension(investigator)

        investigator
    }

}
