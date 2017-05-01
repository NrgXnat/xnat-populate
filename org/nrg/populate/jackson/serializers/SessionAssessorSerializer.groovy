package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.xnat.pojo.experiments.SessionAssessor

class SessionAssessorSerializer extends CustomSerializer<SessionAssessor> {

    @Override
    void serialize(SessionAssessor value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeObjectFieldStart(value.label)
        writeXnatResources(gen, value.resources)
        gen.writeEndObject()
    }

}
