package org.nrg.populate.xnat_objects.extensions.experiments

import groovyx.net.http.Method
import org.nrg.populate.util.Globals
import org.nrg.populate.xnat_objects.experiments.EmptySession

class EmptySessionExtension extends ImagingSessionExtension {

    EmptySessionExtension(EmptySession session) {
        super(session)
    }

    @Override
    protected void uploadSession() {
        Globals.xnatClient.request(Method.PUT) {
            uri.path = "/data/projects/${experiment.subject.project}/subjects/${experiment.subject}/experiments/${experiment}"
            uri.query = ['xsiType' : experiment.dataType.xsiType]

            response.success = {
                println "Empty session '${experiment}' put to project ${experiment.subject.project}..."
            }

            response.failure = { resp ->
                println "Could not put session '${experiment}' to project ${experiment.subject.project} due to ${resp.statusLine}."
            }
        }
    }

}
