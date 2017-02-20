package org.nrg.populate.xnat_objects.experiments

import groovyx.net.http.Method
import org.nrg.populate.util.Globals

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
