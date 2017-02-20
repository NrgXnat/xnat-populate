package org.nrg.populate.xnat_collections

import org.nrg.populate.util.Globals
import org.nrg.populate.xnat_objects.Pipeline

import static groovyx.net.http.ContentType.URLENC
import static groovyx.net.http.Method.POST

class Pipelines {

    public static Map<String, Pipeline> pipelines = new HashMap<>()

    static addPipeline(String name, Pipeline pipeline) {
        pipelines[name] = pipeline
    }

    static Pipeline getPipeline(String pipeline) {
        pipelines[pipeline].deepCopy()
    }

    static boolean has(String pipeline) {
        pipelines.containsKey(pipeline)
    }

    static void addToSite(Pipeline pipeline) {
        setup(pipeline, "Successfully added pipeline ${pipeline.name} to the site.", "Failed to add pipeline ${pipeline.name} to the site")
    }

    static void addToProject(Pipeline pipeline) {
        setup(pipeline, "Successfully added pipeline ${pipeline.name} to project.", "Failed to add pipeline ${pipeline.name} to project")
    }

    private static void setup(Pipeline pipeline, String successMessage, String failureMessage) {
        Globals.xnatClient.request(POST) {
            uri.path = '/app/action/ManagePipeline'
            send(URLENC, pipeline.properties)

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
