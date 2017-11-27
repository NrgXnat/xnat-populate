package org.nrg.populate.injector.injectors

import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.injector.XnatProjectInjector
import org.nrg.populate.util.Globals
import org.nrg.xnat.pogo.Project

class XPopAboutResourceSuppressor implements XnatProjectInjector {

    @Override
    void initialize(ObjectCodec codec, JsonNode node) {}

    @Override
    String injectorKey() {
        'suppress_xpop_resources'
    }

    @Override
    void injectData(Project project, JsonNode projectNode) {
        project.projectResources.remove(project.projectResources.find { it.folder == Globals.XPOP_METADATA_RESOURCE })
    }

}
