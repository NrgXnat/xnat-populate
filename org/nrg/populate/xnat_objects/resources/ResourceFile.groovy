package org.nrg.populate.xnat_objects.resources

import com.fasterxml.jackson.databind.annotation.JsonSerialize
import org.apache.commons.lang.StringUtils
import org.apache.http.entity.mime.MultipartEntity
import org.apache.http.entity.mime.content.FileBody
import org.nrg.populate.jackson.serializers.ResourceFileSerializer
import org.nrg.populate.util.Globals
import org.nrg.populate.util.SerializationUtils

import static groovyx.net.http.Method.*

@JsonSerialize(using = ResourceFileSerializer.class)
class ResourceFile {

    private String name
    private Resource resourceFolder
    private boolean unzip = false
    private String content = null

    ResourceFile(String name) {
        this.name = name
    }

    ResourceFile() {}

    String getName() {
        return name
    }

    void setName(String name) {
        this.name = name
    }

    Resource getResourceFolder() {
        return resourceFolder
    }

    void setResourceFolder(Resource resourceFolder) {
        this.resourceFolder = resourceFolder
    }

    boolean getUnzip() {
        return unzip
    }

    void setUnzip(boolean unzip) {
        this.unzip = unzip
    }

    String getContent() {
        return content
    }

    void setContent(String content) {
        this.content = content
    }

    boolean isComplex() {
        (name != null && name.contains('/')) || unzip || StringUtils.isNotEmpty(content)
    }

    void upload() {
        Globals.xnatClient.request(PUT) {
            uri.path = "${resourceFolder.resourceUrl()}/resources/${resourceFolder.folder}/files"
            uri.query = SerializationUtils.serializeToMap(owner)

            requestContentType: 'multipart/form-data'

            MultipartEntity entity = new MultipartEntity()
            entity.addPart('content', new FileBody(new File("${resourceFolder.effectivePath}/${name}")))
            it.entity = entity

            response.success = { resp ->
                println "Uploaded file '${name}' to resource folder '${resourceFolder.folder}'..."
            }

            response.failure = { resp ->
                println "Could not create '${name}' due to ${resp.statusLine}..."
            }
        }
    }
}
