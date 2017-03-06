package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.enums.ExecutionMode
import org.nrg.populate.util.Globals
import org.nrg.populate.xnat_objects.Subject
import org.nrg.populate.xnat_objects.experiments.Experiment
import org.nrg.populate.xnat_objects.experiments.NonimagingAssessor
import org.nrg.populate.xnat_objects.experiments.SimpleSession

class SubjectSerializer extends CustomSerializer<Subject> {

    @Override
    void serialize(Subject value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        switch (Globals.mode) {
            case ExecutionMode.CREATE:
            case ExecutionMode.ADD:
                gen.writeStartObject()
                writeStandardValues(gen, value)
                break
            case ExecutionMode.EXPORT:
                gen.writeObjectFieldStart(value.label)
                writeStandardValues(gen, value)
                writeXnatResources(gen, value.resources)
                writeExperiments(gen, value)
                // TODO: shares
        }

        gen.writeEndObject()
    }

    private void writeStandardValues(JsonGenerator gen, Subject subject) {
        writeStringFieldIfNonempty(gen, 'gender', subject.gender)
        writeIntFieldIfNonzero(gen, 'yob', subject.yob)
        writeIntFieldIfNonzero(gen, 'age', subject.age)
        writeStringFieldIfNonempty(gen, 'handedness', subject.handedness)
        writeIntFieldIfNonzero(gen, 'education', subject.education)
        writeStringFieldIfNonempty(gen, 'race', subject.race)
        writeStringFieldIfNonempty(gen, 'ethnicity', subject.ethnicity)
        writeIntFieldIfNonzero(gen, 'height', subject.height)
        writeIntFieldIfNonzero(gen, 'weight', subject.weight)
        writeStringFieldIfNonempty(gen, 'src', subject.src)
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
