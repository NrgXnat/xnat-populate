package org.nrg.populate.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.xnat_objects.experiments.Scan

class ScanSerializer extends CustomSerializer<Scan> {

    @Override
    void serialize(Scan value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject()

        addStringPropertyIfNonnull(gen, 'xsiType', value.xsiType)
        addStringPropertyIfNonnull(gen, 'type', value.type)
        addStringPropertyIfNonnull(gen, 'series_description', value.seriesDescription)
        addStringPropertyIfNonnull(gen, 'note', value.note)
        addStringPropertyIfNonnull(gen, 'quality', value.quality)

        gen.writeEndObject()
    }

}
