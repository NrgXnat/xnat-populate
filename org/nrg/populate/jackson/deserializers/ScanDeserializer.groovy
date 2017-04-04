package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.extensions.experiments.ScanExtension
import org.nrg.xnat.pojo.experiments.Scan
import org.nrg.xnat.pojo.resources.ScanResource

class ScanDeserializer extends CustomDeserializer<Scan> {

    @Override
    Scan deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        final JsonNode node = p.codec.readTree(p)
        final Scan scan = new Scan()
        final ScanExtension extension = new ScanExtension(scan)

        setStringIfNonnull(node, 'ID', scan.&setId)
        setStringIfNonnull(node, 'id', scan.&setId)
        setStringIfNonnull(node, 'xsiType', scan.&setXsiType)
        setStringIfNonnull(node, 'seriesDescription', scan.&setSeriesDescription)
        setStringIfNonnull(node, 'type', scan.&setType)
        setStringIfNonnull(node, 'note', scan.&setNote)
        setStringIfNonnull(node, 'quality', scan.&setQuality)
        setResources(node, p.codec, ScanResource, scan.&setScanResources)

        scan
    }
}
