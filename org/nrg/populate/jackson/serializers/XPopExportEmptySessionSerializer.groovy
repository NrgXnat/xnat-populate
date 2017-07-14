package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import org.nrg.xnat.pojo.experiments.ImagingSession

class XPopExportEmptySessionSerializer extends XPopExportSessionSerializer {

    @Override
    protected void injectAdditionalFields(JsonGenerator gen, ImagingSession session) {
        gen.writeStringField('src', 'empty')
        gen.writeStringField('xsiType', session.dataType.xsiType)
    }

}
