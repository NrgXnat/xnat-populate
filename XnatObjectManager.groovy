import groovyx.net.http.HTTPBuilder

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
