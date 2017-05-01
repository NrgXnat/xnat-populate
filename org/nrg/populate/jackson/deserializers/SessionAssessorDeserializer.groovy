package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.extensions.experiments.SessionAssessorExtension
import org.nrg.xnat.pojo.experiments.SessionAssessor
import org.nrg.xnat.pojo.resources.SessionAssessorResource

class SessionAssessorDeserializer extends ExperimentDeserializer<SessionAssessor> {

    @Override
    SessionAssessor deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        final JsonNode node = p.codec.readTree(p)
        final SessionAssessor assessor = new SessionAssessor()
        final SessionAssessorExtension extension = new SessionAssessorExtension(assessor)
        setCommonFields(node, assessor, p.codec, SessionAssessorResource)
        assessor
    }

}
