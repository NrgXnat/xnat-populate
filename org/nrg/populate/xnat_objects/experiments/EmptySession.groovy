package org.nrg.populate.xnat_objects.experiments

import com.fasterxml.jackson.databind.annotation.JsonSerialize
import groovyx.net.http.Method
import org.nrg.populate.jackson.serializers.EmptySessionSerializer
import org.nrg.populate.util.Globals

/**
 * 'Empty' in the sense that the session is created through the experiments API with things added later (instead of via session REST import)
 */
@JsonSerialize(using = EmptySessionSerializer)
class EmptySession extends ImagingSession {

    @Override
    protected void uploadSession() {
        Globals.xnatClient.request(Method.PUT) {
            uri.path = "/data/projects/${subject.project.id}/subjects/${subject.label}/experiments/${label}"
            uri.query = ['xsiType' : xsiType]

            response.success = {
                println "Empty session '${label}' put to project ${subject.project.id}..."
            }

            response.failure = { resp ->
                println "Could not put session '${label}' to project ${subject.project.id} due to ${resp.statusLine}."
            }
        }
    }

}
