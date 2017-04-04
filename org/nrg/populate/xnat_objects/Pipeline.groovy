package org.nrg.populate.xnat_objects

import org.nrg.populate.util.Globals

import static groovyx.net.http.ContentType.URLENC
import static groovyx.net.http.Method.POST

class Pipeline {

    private String name
    private Map<String, String> properties = new HashMap<>()

    Pipeline(String name, Map<String, String> properties) {
        this.name = name
        if (properties != null) this.properties.putAll(properties)
    }

    String getName() {
        return name
    }

    void setName(String name) {
        this.name = name
    }

    Map<String, String> getProperties() {
        return properties
    }

    void setProperties(Map<String, String> properties) {
        this.properties = properties
    }

    void put(String property, String value) {
        properties[property] = value
    }

    void putAll(Map<String, String> additionalProperties) {
        properties.putAll(additionalProperties)
    }

    Pipeline deepCopy() {
        new Pipeline(name, properties)
    }

    void addToSite() {
        setup("Successfully added pipeline ${name} to the site.", "Failed to add pipeline ${name} to the site")
    }

    void addToProject() {
        setup("Successfully added pipeline ${name} to project.", "Failed to add pipeline ${name} to project")
    }

    private void setup(String successMessage, String failureMessage) {
        Globals.xnatClient.request(POST) {
            uri.path = '/app/action/ManagePipeline'
            send(URLENC, properties)

            response.success = { resp, reader ->
                assert resp.statusLine.getStatusCode() == 200
                println successMessage
            }

            response.failure = { resp, reader ->
                println "${failureMessage} due to ${resp.statusLine}."
            }
        }
    }
}
