package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.extensions.experiments.SessionAssessorExtension
import org.nrg.xnat.pojo.experiments.SessionAssessor
import org.nrg.xnat.pojo.resources.SessionAssessorResource

class XPopSessionAssessorDeserializer extends XPopExperimentDeserializer<SessionAssessor> {

    @Override
    SessionAssessor deserialize(ObjectCodec codec, JsonNode node) throws IOException, JsonProcessingException {
        final SessionAssessor assessor = new SessionAssessor()
        final SessionAssessorExtension extension = new SessionAssessorExtension(assessor)
        setCommonFields(node, assessor, codec, SessionAssessorResource)
        assessor
    }

}
