package org.nrg.populate.xnat_managers

import groovyx.net.http.HTTPBuilder
import org.nrg.populate.Scope

class XnatObjectManager {
    protected final HTTPBuilder restClient
    protected final Scope scope
    protected final ResourceManager resourceManager

    public XnatObjectManager(HTTPBuilder restClient, Scope scope) {
        this.restClient = restClient
        this.scope = scope
        resourceManager = new ResourceManager(restClient, scope)
    }
}
