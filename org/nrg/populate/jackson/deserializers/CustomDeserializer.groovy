package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.deser.std.StdDeserializer
import com.fasterxml.jackson.databind.node.ObjectNode
import org.nrg.populate.xnat_objects.extensions.ShareExtension
import org.nrg.xnat.pojo.Share
import org.nrg.xnat.pojo.resources.Resource

abstract class CustomDeserializer<T> extends StdDeserializer<T> {

    protected static final NESTED_STRING_MAP = new TypeReference<Map<String, Map<String, String>>>() {}

    protected CustomDeserializer(Class<T> aClass) {
        super(aClass)
    }

    protected CustomDeserializer() {
        this(null)
    }

    protected void setStringIfNonnull(JsonNode parentNode, String field, Closure method) {
        if (fieldNonnull(parentNode, field)) method(parentNode.get(field).asText())
    }

    protected void setIntIfNonzero(JsonNode parentNode, String field, Closure method) {
        if (fieldNonnull(parentNode, field) && parentNode.get(field).intValue() != 0) method(parentNode.get(field).intValue())
    }

    protected void setBoolean(JsonNode parentNode, String field, Closure method) {
        if (parentNode.has(field)) method(parentNode.get(field).asBoolean())
    }

    protected void setSpacedStringAsList(JsonNode parentNode, String field, Closure method) {
        if (fieldNonnull(parentNode, field)) method(parentNode.get(field).asText().split(" ") as List)
    }

    protected void setObject(JsonNode parentNode, String field, ObjectCodec codec, Class objectClass, Closure method) {
        if (fieldNonnull(parentNode, field)) {
            method(readObject(parentNode.get(field), codec, objectClass))
        }
    }

    protected void setObjectList(JsonNode parentNode, String field, ObjectCodec codec, Class objectClass, Closure method) {
        if (fieldNonnull(parentNode, field)) {
            method((codec as ObjectMapper).readerFor(objectClass).readValues(parentNode.get(field).toString()).readAll())
        }
    }

    protected void setSimpleStringList(JsonNode parentNode, String field, Closure method) {
        if (fieldNonnull(parentNode, field)) {
            method(
                    parentNode.get(field).collect { textNode ->
                        textNode.asText()
                    }
            )
        }
    }

    protected void setMapList(JsonNode parentNode, String field, ObjectCodec codec, Class objectClass, String injectKeyAs, Closure setListMethod) {
        if (fieldNonnull(parentNode, field)) {
            setListMethod(parentNode.get(field).fields().collect { entry ->
                final JsonNode objectNode = entry.value
                (objectNode as ObjectNode).put(injectKeyAs, entry.key)
                readObject(objectNode, codec, objectClass)
            })
        }
    }

    protected void setResources(JsonNode parentNode, ObjectCodec codec, Class<? extends Resource> resourceClass, Closure setResourceMethod) {
        setMapList(parentNode, 'resources', codec, resourceClass, 'label', setResourceMethod)
    }

    protected void setShares(JsonNode parentNode, ObjectCodec codec, Closure setShareMethod) {
        if (fieldNonnull(parentNode, 'share')) {
            setShareMethod(parentNode.get('share').fields().collect { entry ->
                final Share share = new Share().destinationProject(entry.key).destinationLabel(entry.value.asText())
                share.extension(new ShareExtension(share))
            })
        }
    }

    protected boolean fieldNonnull(JsonNode parentNode, String field) {
        parentNode.has(field) && !parentNode.get(field).isNull()
    }

    protected <X> X readObject(JsonNode node, ObjectCodec codec, Class<X> objectClass) {
        (codec as ObjectMapper).readValue(node.toString(), objectClass)
    }

    protected <X> List<X> readMapObjectList(JsonNode node, ObjectCodec codec, Class<X> objectClass, String injectKeyAs) {
        node.fields().collect { entry ->
            final JsonNode objectNode = entry.value
            (objectNode as ObjectNode).put(injectKeyAs, entry.key)
            readObject(objectNode, codec, objectClass)
        }
    }

}
