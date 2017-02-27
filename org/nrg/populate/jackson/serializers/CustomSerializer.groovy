package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.ser.std.StdSerializer
import org.apache.commons.lang.StringUtils

abstract class CustomSerializer<T> extends StdSerializer<T> {

    protected CustomSerializer(Class<T> aClass) {
        super(aClass)
    }

    protected CustomSerializer() {
        this(null)
    }

    protected writeStringFieldIfNonnull = { JsonGenerator generator, String key, String value ->
        if (value != null) generator.writeStringField(key, value)
    }

    protected writeIntFieldIfNonzero = { JsonGenerator generator, String key, int value ->
        if (value != 0) generator.writeNumberField(key, value)
    }

    protected writeListFieldIfNonempty = { JsonGenerator generator, String field, List list ->
        if (list != null && !list.isEmpty()) generator.writeObjectField(field, list)
    }

    protected writeObjectFieldIfNonnull = { JsonGenerator generator, String field, Object object ->
        if (object != null) generator.writeObjectField(field, object)
    }

}
