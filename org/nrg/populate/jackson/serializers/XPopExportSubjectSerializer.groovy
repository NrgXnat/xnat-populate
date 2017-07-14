package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.xnat_objects.experiments.SimpleSession
import org.nrg.xnat.jackson.serializers.SubjectSerializer
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.experiments.Experiment
import org.nrg.xnat.pojo.experiments.NonimagingAssessor

@SuppressWarnings("GroovyAssignabilityCheck")
class XPopExportSubjectSerializer extends SubjectSerializer {

    @Override
    void serialize(Subject value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeObjectFieldStart(value.label)

        writeStandardValues(gen, value)
        writeXnatResources(gen, value.resources)
        writeExperiments(gen, value)
        // TODO: shares

        gen.writeEndObject()
    }

    private void writeExperiments(JsonGenerator gen, Subject subject) {
        final List<String> simple = []
        final List<String> nonimagingAssessors = []
        final List<Experiment> complex = []

        subject.experiments.each { experiment ->
            if (experiment instanceof SimpleSession) {
                simple << experiment.label
            } else if (experiment instanceof NonimagingAssessor) {
                nonimagingAssessors << experiment.label
            } else {
                complex << experiment
            }
        }

        writeListFieldIfNonempty(gen, 'sessions', simple)
        writeListFieldIfNonempty(gen, 'assessors', nonimagingAssessors)
        writeObjectListIfNonempty(gen, 'complexSessions', complex)
    }

}
