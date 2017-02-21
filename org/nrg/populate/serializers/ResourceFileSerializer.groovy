package org.nrg.populate.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.xnat_objects.experiments.Scan
import org.nrg.populate.xnat_objects.resources.ResourceFile

class ResourceFileSerializer extends CustomSerializer<ResourceFile> {

    @Override
    void serialize(ResourceFile value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject()

        gen.writeBooleanField('extract', value.unzip)
        addStringPropertyIfNonnull(gen, 'content', value.content)

        gen.writeEndObject()
    }

}
