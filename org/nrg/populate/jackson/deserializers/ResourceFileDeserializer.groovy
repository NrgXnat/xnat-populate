package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.extensions.ResourceFileExtension
import org.nrg.xnat.pojo.resources.ResourceFile

class ResourceFileDeserializer extends CustomDeserializer<ResourceFile> {

    @Override
    ResourceFile deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        final JsonNode node = p.codec.readTree(p)
        final ResourceFile resourceFile = new ResourceFile()
        final ResourceFileExtension extension = new ResourceFileExtension(resourceFile)

        setBoolean(node, 'unzip', resourceFile.&setUnzip)
        setStringIfNonnull(node, 'name', resourceFile.&setName)
        setStringIfNonnull(node, 'content', resourceFile.&setContent)

        resourceFile
    }
}
