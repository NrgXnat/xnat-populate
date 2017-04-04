package org.nrg.populate.xnat_objects.extensions

import org.apache.commons.lang3.StringUtils
import org.apache.http.entity.mime.MultipartEntity
import org.apache.http.entity.mime.content.FileBody
import org.nrg.populate.util.Globals
import org.nrg.populate.util.SerializationUtils
import org.nrg.xnat.Extension
import org.nrg.xnat.pojo.resources.Resource
import org.nrg.xnat.pojo.resources.ResourceFile

import static groovyx.net.http.Method.PUT

class ResourceFileExtension implements Extension<ResourceFile> {

    ResourceFile file

    ResourceFileExtension(ResourceFile file) {
        setFile(file)
        file.extension(this)
    }

    boolean isComplex() {
        (file.name != null && file.name.contains('/')) || file.unzip || StringUtils.isNotEmpty(file.content)
    }

    void upload() {
        Globals.xnatClient.request(PUT) {
            final Resource resource = file.resourceFolder

            uri.path = "${resource.resourceUrl()}/resources/${resource.folder}/files"
            uri.query = SerializationUtils.serializeToMap(file)

            requestContentType: 'multipart/form-data'

            MultipartEntity entity = new MultipartEntity()
            entity.addPart('content', new FileBody(new File("${(resource.extension as ResourceExtension).effectivePath}/${file.name}")))
            it.entity = entity

            response.success = { resp ->
                println "Uploaded file '${file.name}' to resource folder '${resource.folder}'..."
            }

            response.failure = { resp ->
                println "Could not create '${file.name}' due to ${resp.statusLine}..."
            }
        }
    }

}
