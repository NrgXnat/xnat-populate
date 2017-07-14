package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.experiments.SimpleSession
import org.nrg.populate.xnat_objects.extensions.SubjectExtension
import org.nrg.populate.xnat_objects.extensions.experiments.NonimagingAssessorExtension
import org.nrg.populate.xnat_objects.extensions.experiments.SimpleSessionExtension
import org.nrg.xnat.jackson.deserializers.SubjectDeserializer
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.experiments.ImagingSession
import org.nrg.xnat.pojo.experiments.NonimagingAssessor
import org.nrg.xnat.pojo.resources.SubjectResource

class XPopSubjectDeserializer extends SubjectDeserializer {

    @Override
    Subject deserialize(ObjectCodec codec, JsonNode node) throws IOException, JsonProcessingException {
        final Subject subject = super.deserialize(codec, node)
        final SubjectExtension extension = new SubjectExtension(subject)

        setResources(node, codec, SubjectResource, subject.&setResources)

        new XPopShareDeserializer().setShares(node, subject.&setShares)

        setMapList(node, 'complexSessions', codec, ImagingSession, 'label', subject.&setExperiments)

        if (fieldNonnull(node, 'sessions')) {
            node.get('sessions').each { session ->
                final SimpleSession simpleSession = new SimpleSession(session.asText())
                final SimpleSessionExtension sessionExtension = new SimpleSessionExtension(simpleSession)
                subject.addExperiment(simpleSession)
            }
        }

        if (fieldNonnull(node, 'assessors')) {
            node.get('assessors').each { assessorNode ->
                final NonimagingAssessor assessor = new NonimagingAssessor().label(assessorNode.asText()) as NonimagingAssessor
                final NonimagingAssessorExtension assessorExtension = new NonimagingAssessorExtension(assessor)
                subject.addExperiment(assessor)
            }
        }

        subject
    }
}