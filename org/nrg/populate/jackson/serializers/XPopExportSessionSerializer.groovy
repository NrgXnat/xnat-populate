package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.xnat_objects.experiments.SimpleSessionAssessor
import org.nrg.xnat.jackson.serializers.CustomSerializer
import org.nrg.xnat.pojo.experiments.ImagingSession
import org.nrg.xnat.pojo.experiments.SessionAssessor

@SuppressWarnings("GroovyAssignabilityCheck")
class XPopExportSessionSerializer extends CustomSerializer<ImagingSession> {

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
        final List<String> simpleLabels = []
        final List<SessionAssessor> complexAssessors = []

        session.assessors.each { assessor ->
            if (assessor instanceof SimpleSessionAssessor) {
                simpleLabels << assessor.label
            } else {
                complexAssessors << assessor
            }
        }
        writeListFieldIfNonempty(gen, 'assessors', simpleLabels)
        writeObjectListIfNonempty(gen, 'complexAssessors', complexAssessors)
    }

    protected void injectAdditionalFields(JsonGenerator gen, ImagingSession session) {}

}
