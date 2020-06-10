package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.tcia.TciaStudyRequest
import org.nrg.populate.xnat_objects.extensions.experiments.TciaStudyExtension
import org.nrg.xnat.pogo.experiments.ImagingSession

class XPopTciaStudyDeserializer extends XPopExperimentDeserializer {

    public static final XPopTciaStudyDeserializer INSTANCE = new XPopTciaStudyDeserializer()

    @Override
    ImagingSession deserialize(ObjectCodec codec, JsonNode node) throws IOException, JsonProcessingException {
        final ImagingSession session = new ImagingSession()
        setObject(node, 'tciaRequest', codec, TciaStudyRequest, new TciaStudyExtension(session).&setTciaStudyRequest)
        session
    }

}
