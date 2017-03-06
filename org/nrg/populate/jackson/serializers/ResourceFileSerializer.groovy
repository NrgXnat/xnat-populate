package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.enums.ExecutionMode
import org.nrg.populate.util.Globals
import org.nrg.populate.xnat_objects.resources.ResourceFile

class ResourceFileSerializer extends CustomSerializer<ResourceFile> {

    @Override
    void serialize(ResourceFile value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        switch (Globals.mode) {
            case ExecutionMode.ADD:
            case ExecutionMode.CREATE:
                serializeForXnat(value, gen)
                break
            case ExecutionMode.EXPORT:
                serializeForYaml(value, gen)
        }
    }

    private void serializeForXnat(ResourceFile file, JsonGenerator gen) {
        gen.writeStartObject()

        gen.writeBooleanField('extract', file.unzip)
        writeStringFieldIfNonnull(gen, 'content', file.content)

        gen.writeEndObject()
    }

    private void serializeForYaml(ResourceFile file, JsonGenerator gen) {
        gen.writeObjectFieldStart(file.name)

        writeBooleanFileIfTrue(gen, 'unzip', file.unzip)
        writeStringFieldIfNonnull(gen, 'content', file.content)

        gen.writeEndObject()
    }

}
