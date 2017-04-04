package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.extensions.experiments.NonimagingAssessorExtension
import org.nrg.xnat.pojo.experiments.NonimagingAssessor
import org.nrg.xnat.pojo.resources.SubjectAssessorResource

class NonimagingAssessorDeserializer extends ExperimentDeserializer<NonimagingAssessor> {

    @Override
    NonimagingAssessor deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        final JsonNode node = p.codec.readTree(p)
        final NonimagingAssessor assessor = new NonimagingAssessor()
        final NonimagingAssessorExtension extension = new NonimagingAssessorExtension(assessor)

        setCommonFields(node, assessor, p.codec, SubjectAssessorResource)
        assessor
    }
}
