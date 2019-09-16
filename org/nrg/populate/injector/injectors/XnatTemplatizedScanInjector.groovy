package org.nrg.populate.injector.injectors

import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import org.nrg.populate.injector.XnatSessionInjector
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession
import org.nrg.xnat.pogo.experiments.Scan

class XnatTemplatizedScanInjector implements XnatSessionInjector {

    private List<String> archetypalScans = []
    private ObjectMapper mapper

    @Override
    void initialize(ObjectCodec codec, JsonNode node) {
        mapper = codec as ObjectMapper
        node.fields().each { entry ->
            (entry.value as ObjectNode).put('ID', entry.key)
            archetypalScans << entry.value.toString()
        }
    }

    @Override
    String injectorKey() {
        'scan_inject'
    }

    @Override
    void injectData(Project project, Subject subject, ImagingSession session) {
        archetypalScans.each { scanString ->
            final Scan scan = mapper.readValue(scanString.replace('$sessionLabel', session.label), Scan)
            session.addScan(scan)
        }
    }

}
