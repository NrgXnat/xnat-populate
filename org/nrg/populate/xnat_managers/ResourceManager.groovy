package org.nrg.populate.xnat_managers

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.TextNode
import groovyx.net.http.HTTPBuilder
import org.apache.http.entity.mime.MultipartEntity
import org.apache.http.entity.mime.content.FileBody
import org.nrg.populate.Scope

import static groovyx.net.http.Method.*

class ResourceManager {
    private final HTTPBuilder restClient
    private final Scope scope

    public ResourceManager(HTTPBuilder restClient, Scope scope) {
        this.restClient = restClient
        this.scope = scope
    }

    public void uploadResources(JsonNode node) {
        if (node.has('resources')) {
            for (Map.Entry<String, JsonNode> folder in node.resources.fields()) {
                createResourceFolder(folder.key)
                for (TextNode resource in folder.value.files) {
                    uploadFile(folder.key, resource.asText(), folder.value.has('unzip') && folder.value.unzip)
                }
            }
        }
    }

    private void createResourceFolder(String folder) {
        restClient.request(PUT) {
            uri.path = "${getBasePath()}/${folder}"

            response.success = { resp ->
                println "Resource folder ${folder} created..."
            }

            response.failure = { resp ->
                println "Could not create resource folder ${folder} due to ${resp.statusLine}..."
            }
        }
    }

    private void uploadFile(String folder, String file, boolean unzip) {
        restClient.request(POST) {
            uri.path = "${getBasePath()}/${folder}/files"
            uri.query = ['extract': unzip]

            requestContentType: 'multipart/form-data'

            MultipartEntity entity = new MultipartEntity()
            entity.addPart('content', new FileBody(new File("data/${scope.project}/${file}")))
            it.entity = entity

            response.success = { resp ->
                println "Uploaded file ${file} to ${scope.project}..."
            }

            response.failure = { resp ->
                println "Could not upload ${file} due to ${resp.statusLine}..."
            }
        }
    }

    private String getBasePath() {
        "/data/projects/${scope.project}" + (scope.subject != null ? "/subjects/${scope.subject}" : "") + (scope.session != null ? "/experiments/${scope.session}" : "") + (scope.scan != null ? "/scans/${scope.scan}" : "") + "/resources"
    }

}
