package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.extensions.ResourceExtension
import org.nrg.populate.xnat_objects.extensions.ResourceFileExtension
import org.nrg.xnat.pojo.resources.Resource
import org.nrg.xnat.pojo.resources.ResourceFile

class ResourceDeserializer<T extends Resource> extends CustomDeserializer<Resource> {

    ResourceDeserializer(Class<? extends Resource> resourceClass) {
        super(resourceClass)
    }

    @Override
    Resource deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        final JsonNode node = p.codec.readTree(p)
        final Resource resource = handledType().newInstance() as Resource
        final ResourceExtension extension = new ResourceExtension(resource)
        final List<ResourceFile> files = []

        if (fieldNonnull(node, 'files')) {
            files.addAll(node.get('files').collect { file ->
                final ResourceFile resourceFile = new ResourceFile().name(file.asText())
                final ResourceFileExtension resourceFileExtension = new ResourceFileExtension(resourceFile)
                resourceFile
            })
        }

        setStringIfNonnull(node, 'label', resource.&setFolder)

        if (fieldNonnull(node, 'complexFiles')) {
            files.addAll(readMapObjectList(node.get('complexFiles'), p.codec, ResourceFile, 'name'))
        }

        resource.resourceFiles(files)

        setStringIfNonnull(node, 'subFolder', extension.&setSubFolder)

        resource
    }
}
