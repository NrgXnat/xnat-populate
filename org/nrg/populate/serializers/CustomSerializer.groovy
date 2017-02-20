package org.nrg.populate.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.ser.std.StdSerializer

abstract class CustomSerializer<T> extends StdSerializer<T> {

    protected CustomSerializer(Class<T> aClass) {
        super(aClass)
    }

    protected CustomSerializer() {
        this(null)
    }

    protected addStringPropertyIfNonnull = { JsonGenerator generator, String key, String value ->
        if (value != null) generator.writeStringField(key, value)
    }

    protected addIntPropertyIfNonzero = { JsonGenerator generator, String key, int value ->
        if (value != 0) generator.writeNumberField(key, value)
    }

}
