package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.xnat_objects.experiments.ImagingSession

class SessionSerializer extends CustomSerializer<ImagingSession> {

    @Override
    void serialize(ImagingSession value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeObjectFieldStart(value.label)
        writeXnatResources(gen, value.resources)
        writeObjectListIfNonempty(gen, 'scans', value.scans)
        writeAssessors(gen, value)
        injectAdditionalFields(gen, value)
        gen.writeEndObject()
    }

    private writeAssessors(JsonGenerator gen, ImagingSession session) {
        final List<String> labels = session.assessors.collect { it.label }
        writeListFieldIfNonempty(gen, 'assessors', labels)
    }

    protected void injectAdditionalFields(JsonGenerator gen, ImagingSession session) {}

}
