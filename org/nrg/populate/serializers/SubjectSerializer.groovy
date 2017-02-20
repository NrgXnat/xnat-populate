package org.nrg.populate.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.xnat_objects.Subject

class SubjectSerializer extends CustomSerializer<Subject> {

    @Override
    void serialize(Subject value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject()

        addStringPropertyIfNonnull(gen, 'gender', value.gender)
        addIntPropertyIfNonzero(gen, 'yob', value.yob)
        addIntPropertyIfNonzero(gen, 'age', value.age)
        addStringPropertyIfNonnull(gen, 'handedness', value.handedness)
        addIntPropertyIfNonzero(gen, 'education', value.education)
        addStringPropertyIfNonnull(gen, 'race', value.race)
        addStringPropertyIfNonnull(gen, 'ethnicity', value.ethnicity)
        addIntPropertyIfNonzero(gen, 'height', value.height)
        addIntPropertyIfNonzero(gen, 'weight', value.weight)
        addStringPropertyIfNonnull(gen, 'src', value.src)

        gen.writeEndObject()
    }

}
