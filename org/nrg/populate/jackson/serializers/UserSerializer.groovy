package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.enums.ExecutionMode
import org.nrg.populate.util.Globals
import org.nrg.xnat.pojo.User

class UserSerializer extends CustomSerializer<User> {

    @Override
    void serialize(User value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        switch (Globals.mode) {
            case ExecutionMode.EXPORT:
                gen.writeString(value.username)
                break
            case ExecutionMode.ADD:
            case ExecutionMode.CREATE:
                gen.writeStartObject()

                writeStringFieldIfNonempty(gen, 'username', value.username)
                writeStringFieldIfNonempty(gen, 'password', value.password)
                writeStringFieldIfNonempty(gen, 'email', value.email)
                writeStringFieldIfNonempty(gen, 'firstName', value.firstName)
                writeStringFieldIfNonempty(gen, 'lastName', value.lastName)
                gen.writeBooleanField('verified', value.verified)
                gen.writeBooleanField('enabled', value.enabled)

                gen.writeEndObject()
        }
    }
}
