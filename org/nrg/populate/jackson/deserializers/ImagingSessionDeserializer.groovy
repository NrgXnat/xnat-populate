package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.experiments.EmptySession
import org.nrg.populate.xnat_objects.experiments.SimpleSessionAssessor
import org.nrg.populate.xnat_objects.extensions.experiments.EmptySessionExtension
import org.nrg.populate.xnat_objects.extensions.experiments.ImagingSessionExtension
import org.nrg.populate.xnat_objects.extensions.experiments.SessionAssessorExtension
import org.nrg.populate.xnat_objects.extensions.experiments.SimpleSessionAssessorExtension
import org.nrg.xnat.pojo.experiments.ImagingSession
import org.nrg.xnat.pojo.experiments.Scan
import org.nrg.xnat.pojo.experiments.SessionAssessor
import org.nrg.xnat.pojo.resources.SubjectAssessorResource

class ImagingSessionDeserializer extends ExperimentDeserializer<ImagingSession> {

    @Override
    ImagingSession deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        final JsonNode node = p.codec.readTree(p)
        final ImagingSession session
        final ImagingSessionExtension extension

        if (node.has('src') && node.get('src').asText() == 'empty') {
            session = new EmptySession()
            extension = new EmptySessionExtension(session)
        } else {
            session = new ImagingSession()
            extension = new ImagingSessionExtension(session)
        }

        setCommonFields(node, session, p.codec, SubjectAssessorResource)
        setMapList(node, 'scans', p.codec, Scan, 'id', session.&setScans)

        setMapList(node, 'complexAssessors', p.codec, SessionAssessor, 'label', session.&setAssessors)

        setObject(node, 'pipelines', p.codec, Map, session.extension.&setPipelines)

        if (fieldNonnull(node, 'assessors')) {
            node.get('assessors').each { assessor ->
                final SessionAssessor sessionAssessor = new SimpleSessionAssessor(assessor.asText())
                final SessionAssessorExtension sessionAssessorExtension = new SimpleSessionAssessorExtension(sessionAssessor)
                session.addAssessor(sessionAssessor)
            }
        }

        session
    }

}
