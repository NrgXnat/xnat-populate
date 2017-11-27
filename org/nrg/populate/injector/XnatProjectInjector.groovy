package org.nrg.populate.injector

import com.fasterxml.jackson.databind.JsonNode
import org.nrg.xnat.pogo.Project

interface XnatProjectInjector extends XnatParserInjector {

    void injectData(Project project, JsonNode projectNode)

}
