package org.nrg.populate.injector.injectors

import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.nrg.populate.injector.XnatSubjectInjector
import org.nrg.populate.xnat_objects.experiments.SimpleSession
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession

class XnatSimpleSessionInjector implements XnatSubjectInjector {

    private ObjectCodec codec
    private String sessionLabel

    @Override
    void initialize(ObjectCodec codec, JsonNode node) {
        this.codec = codec
        sessionLabel = node.asText()
    }

    @Override
    String injectorKey() {
        'simple_session_inject'
    }

    @Override
    void injectData(Project project, Subject subject) {
        final ImagingSession session = (codec as ObjectMapper).readValue(sessionLabel.replace('$subjectLabel', subject.label), SimpleSession)
        subject.addExperiment(session)
    }

}
