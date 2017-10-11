package org.nrg.populate.xnat_objects.injector.injectors

import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import org.nrg.populate.xnat_objects.injector.XnatSessionInjector
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession
import org.nrg.xnat.pogo.experiments.Scan

class XnatTemplatizedScanInjector implements XnatSessionInjector {

    private String archetypalScan
    private ObjectMapper mapper

    @Override
    void initialize(ObjectCodec codec, JsonNode node) {
        mapper = codec as ObjectMapper
        final Map.Entry<String, JsonNode> entry = ++node.fields()
        (entry.value as ObjectNode).put('ID', entry.key)
        archetypalScan = entry.value.toString()
    }

    @Override
    String injectorKey() {
        'scan_inject'
    }

    @Override
    void injectData(Project project, Subject subject, ImagingSession session) {
        final Scan scan = mapper.readValue(archetypalScan.replace('$sessionLabel', session.label), Scan)
        session.addScan(scan)
    }

}
