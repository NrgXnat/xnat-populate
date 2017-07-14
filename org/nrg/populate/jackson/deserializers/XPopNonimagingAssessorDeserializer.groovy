package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.extensions.experiments.NonimagingAssessorExtension
import org.nrg.xnat.pojo.experiments.NonimagingAssessor
import org.nrg.xnat.pojo.resources.SubjectAssessorResource

class XPopNonimagingAssessorDeserializer extends XPopExperimentDeserializer<NonimagingAssessor> {

    @Override
    NonimagingAssessor deserialize(ObjectCodec codec, JsonNode node) throws IOException, JsonProcessingException {
        final NonimagingAssessor assessor = new NonimagingAssessor()
        final NonimagingAssessorExtension extension = new NonimagingAssessorExtension(assessor)

        setCommonFields(node, assessor, codec, SubjectAssessorResource)
        assessor
    }
}
