package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.xnat_objects.experiments.Scan

class ScanSerializer extends CustomSerializer<Scan> {

    @Override
    void serialize(Scan value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject()

        writeStringFieldIfNonnull(gen, 'xsiType', value.xsiType)
        writeStringFieldIfNonnull(gen, 'type', value.type)
        writeStringFieldIfNonnull(gen, 'series_description', value.seriesDescription)
        writeStringFieldIfNonnull(gen, 'note', value.note)
        writeStringFieldIfNonnull(gen, 'quality', value.quality)

        gen.writeEndObject()
    }

}
