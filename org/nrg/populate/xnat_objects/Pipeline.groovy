package org.nrg.populate.xnat_objects

import org.nrg.populate.util.Globals

import static groovyx.net.http.ContentType.URLENC
import static groovyx.net.http.Method.POST

class Pipeline {

    private String name
    private Map<String, String> pipelineProperties = new HashMap<>()

    Pipeline(String name, Map<String, String> props) {
        this.name = name
        if (props != null) this.pipelineProperties.putAll(props)
    }

    String getName() {
        return name
    }

    void setName(String name) {
        this.name = name
    }

    void put(String property, String value) {
        pipelineProperties[property] = value
    }

    void putAll(Map<String, String> additionalProperties) {
        pipelineProperties.putAll(additionalProperties)
    }

    Pipeline deepCopy() {
        new Pipeline(name, pipelineProperties)
    }

    void addToSite() {
        pipelineProperties.put('eventSubmit_doAdd', 'Add')
        setup("Successfully added pipeline ${name} to the site.", "Failed to add pipeline ${name} to the site")
        pipelineProperties.remove('eventSubmit_doAdd')
    }

    void addToProject() {
        pipelineProperties.put('eventSubmit_doAddprojectpipeline', 'Submit')
        setup("Successfully added pipeline ${name} to project.", "Failed to add pipeline ${name} to project")
        pipelineProperties.remove('eventSubmit_doAddprojectpipeline')
    }

    private void setup(String successMessage, String failureMessage) {
        Globals.xnatClient.request(POST) {
            uri.path = 'app/action/ManagePipeline'
            send(URLENC, pipelineProperties)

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
