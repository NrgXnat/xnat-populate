package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.xnat_objects.extensions.ResourceExtension
import org.nrg.populate.xnat_objects.extensions.ResourceFileExtension
import org.nrg.xnat.jackson.serializers.CustomSerializer
import org.nrg.xnat.pojo.resources.Resource
import org.nrg.xnat.pojo.resources.ResourceFile

@SuppressWarnings("GroovyAssignabilityCheck")
class XPopExportResourceSerializer extends CustomSerializer<Resource> {

    @Override
    void serialize(Resource value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeObjectFieldStart(value.folder)

        final List<ResourceFile> complexFiles, simpleFiles
        (complexFiles, simpleFiles) = value.resourceFiles.split { (it.extension as ResourceFileExtension).isComplex() }

        if (!simpleFiles.isEmpty()) {
            gen.writeObjectField('files', simpleFiles.collect { it.name })
        }

        writeObjectListIfNonempty(gen, 'complexFiles', complexFiles)
        writeStringFieldIfNonempty(gen, 'subFolder', (value.extension as ResourceExtension).subFolder)

        gen.writeEndObject()
    }
}
