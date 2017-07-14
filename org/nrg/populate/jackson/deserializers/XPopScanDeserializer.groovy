package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.extensions.experiments.ScanExtension
import org.nrg.xnat.jackson.deserializers.ScanDeserializer
import org.nrg.xnat.pojo.experiments.Scan
import org.nrg.xnat.pojo.resources.ScanResource

class XPopScanDeserializer extends ScanDeserializer {

    @Override
    Scan deserialize(ObjectCodec codec, JsonNode node) throws IOException, JsonProcessingException {
        final Scan scan = super.deserialize(codec, node)
        final ScanExtension extension = new ScanExtension(scan)

        setStringIfNonnull(node, 'xsiType', scan.&setXsiType)
        setResources(node, codec, ScanResource, scan.&setScanResources)

        scan
    }
}
