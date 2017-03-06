package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.xnat_objects.resources.Resource
import org.nrg.populate.xnat_objects.resources.ResourceFile

class ResourceSerializer extends CustomSerializer<Resource> {

    @Override
    void serialize(Resource value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeObjectFieldStart(value.folder)

        final List<ResourceFile> complexFiles, simpleFiles
        (complexFiles, simpleFiles) = value.resourceFiles.split { it.isComplex() }

        if (!simpleFiles.isEmpty()) {
            gen.writeObjectField('files', simpleFiles.collect { it.name })
        }

        writeObjectListIfNonempty(gen, 'complexFiles', complexFiles)
        writeStringFieldIfNonempty(gen, 'subFolder', value.subFolder)

        gen.writeEndObject()
    }
}
