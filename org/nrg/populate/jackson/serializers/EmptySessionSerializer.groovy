package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import org.nrg.populate.xnat_objects.experiments.ImagingSession

class EmptySessionSerializer extends SessionSerializer {

    @Override
    protected void injectAdditionalFields(JsonGenerator gen, ImagingSession session) {
        gen.writeStringField('src', 'empty')
        gen.writeStringField('xsiType', session.xsiType)
    }
}
