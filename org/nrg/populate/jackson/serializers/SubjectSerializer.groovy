package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.xnat_objects.Subject

class SubjectSerializer extends CustomSerializer<Subject> {

    @Override
    void serialize(Subject value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject()

        writeStringFieldIfNonnull(gen, 'gender', value.gender)
        writeIntFieldIfNonzero(gen, 'yob', value.yob)
        writeIntFieldIfNonzero(gen, 'age', value.age)
        writeStringFieldIfNonnull(gen, 'handedness', value.handedness)
        writeIntFieldIfNonzero(gen, 'education', value.education)
        writeStringFieldIfNonnull(gen, 'race', value.race)
        writeStringFieldIfNonnull(gen, 'ethnicity', value.ethnicity)
        writeIntFieldIfNonzero(gen, 'height', value.height)
        writeIntFieldIfNonzero(gen, 'weight', value.weight)
        writeStringFieldIfNonnull(gen, 'src', value.src)

        gen.writeEndObject()
    }

}
