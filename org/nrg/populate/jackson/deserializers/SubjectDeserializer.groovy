package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.xnat_objects.experiments.SimpleSession
import org.nrg.populate.xnat_objects.extensions.SubjectExtension
import org.nrg.populate.xnat_objects.extensions.experiments.NonimagingAssessorExtension
import org.nrg.populate.xnat_objects.extensions.experiments.SimpleSessionExtension
import org.nrg.xnat.pojo.Share
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.experiments.ImagingSession
import org.nrg.xnat.pojo.experiments.NonimagingAssessor
import org.nrg.xnat.pojo.experiments.SubjectAssessor
import org.nrg.xnat.pojo.resources.SubjectResource

class SubjectDeserializer extends CustomDeserializer<Subject> {

    @Override
    Subject deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        final JsonNode node = p.codec.readTree(p)
        final Subject subject = new Subject(null)
        final SubjectExtension extension = new SubjectExtension(subject)

        setStringIfNonnull(node, 'label', subject.&setLabel)
        setStringIfNonnull(node, 'gender', subject.&setGender)
        setIntIfNonzero(node, 'yob', subject.&setYob)
        setIntIfNonzero(node, 'age', subject.&setAge)
        setStringIfNonnull(node, 'handedness', subject.&setHandedness)
        setIntIfNonzero(node, 'height', subject.&setHeight)
        setIntIfNonzero(node, 'weight', subject.&setWeight)
        setStringIfNonnull(node, 'src', subject.&setSrc)
        setIntIfNonzero(node, 'education', subject.&setEducation)
        setStringIfNonnull(node, 'race', subject.&setRace)
        setStringIfNonnull(node, 'ethnicity', subject.&setEthnicity)

        setResources(node, p.codec, SubjectResource, subject.&setResources)

        setShares(node, p.codec, subject.&setShares)

        setMapList(node, 'complexSessions', p.codec, ImagingSession, 'label', subject.&setExperiments)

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