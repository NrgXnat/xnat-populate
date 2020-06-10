package org.nrg.populate.enums

import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.jackson.deserializers.XPopTciaStudyDeserializer
import org.nrg.populate.xnat_objects.experiments.NonImporterSession
import org.nrg.populate.xnat_objects.extensions.experiments.DefaultSubjectAssessorExtension
import org.nrg.populate.xnat_objects.extensions.experiments.SmuggledSessionExtension
import org.nrg.xnat.pogo.experiments.ImagingSession

@SuppressWarnings('GroovyResultOfObjectAllocationIgnored')
enum SessionSource {

    EMPTY ('empty') {
        @Override
        ImagingSession deserialize(ObjectCodec codec, JsonNode node) {
            final ImagingSession session = new NonImporterSession()
            new DefaultSubjectAssessorExtension(session)
            session
        }
    },
    SMUGGLED ('smuggled') {
        @Override
        ImagingSession deserialize(ObjectCodec codec, JsonNode node) {
            final ImagingSession session = new ImagingSession()
            new SmuggledSessionExtension(session)
            session
        }
    },
    TCIA ('tcia') {
        @Override
        ImagingSession deserialize(ObjectCodec codec, JsonNode node) {
            XPopTciaStudyDeserializer.INSTANCE.deserialize(codec, node)
        }
    }

    String key

    SessionSource(String key) {
        setKey(key)
    }

    abstract ImagingSession deserialize(ObjectCodec codec, JsonNode node)

}
