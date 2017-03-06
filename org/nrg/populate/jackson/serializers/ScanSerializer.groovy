package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.enums.ExecutionMode
import org.nrg.populate.util.Globals
import org.nrg.populate.xnat_objects.experiments.Scan

class ScanSerializer extends CustomSerializer<Scan> {

    @Override
    void serialize(Scan value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        switch(Globals.mode) {
            case ExecutionMode.CREATE:
            case ExecutionMode.ADD:
                gen.writeStartObject()
                writeStringFieldIfNonnull(gen, 'series_description', value.seriesDescription)
                writeCommonFields(gen, value)
                break
            case ExecutionMode.EXPORT:
                gen.writeObjectFieldStart(value.id)
                writeStringFieldIfNonnull(gen, 'seriesDescription', value.seriesDescription)
                writeCommonFields(gen, value)
                writeXnatResources(gen, value.scanResources)
                break
        }
        gen.writeEndObject()
    }
    
    private void writeCommonFields(JsonGenerator gen, Scan scan) {
        writeStringFieldIfNonnull(gen, 'xsiType', scan.xsiType)
        writeStringFieldIfNonnull(gen, 'type', scan.type)
        writeStringFieldIfNonnull(gen, 'note', scan.note)
        writeStringFieldIfNonnull(gen, 'quality', scan.quality)
    }

}
