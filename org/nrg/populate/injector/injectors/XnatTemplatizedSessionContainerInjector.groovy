package org.nrg.populate.injector.injectors

import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.nrg.populate.injector.XnatSessionInjector
import org.nrg.populate.xnat_objects.extensions.experiments.DefaultSessionExtension
import org.nrg.xnat.jackson.deserializers.CustomDeserializer
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession

class XnatTemplatizedSessionContainerInjector implements XnatSessionInjector {

    private String archetypalContainer
    private ObjectMapper mapper

    @Override
    void initialize(ObjectCodec codec, JsonNode node) {
        mapper = codec as ObjectMapper
        archetypalContainer = node.toString()
    }

    @Override
    String injectorKey() {
        'session_container_inject'
    }

    @SuppressWarnings("GroovyAssignabilityCheck")
    @Override
    void injectData(Project project, Subject subject, ImagingSession session) {
        final DefaultSessionExtension extension = session.extension ?: new DefaultSessionExtension(session)
        extension.setContainers(mapper.readValue(archetypalContainer, CustomDeserializer.NESTED_STRING_MAP))
    }

}
