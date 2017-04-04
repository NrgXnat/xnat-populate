package org.nrg.populate.xnat_objects.extensions

import groovyx.net.http.Method
import org.nrg.populate.util.Globals
import org.nrg.xnat.Extension
import org.nrg.xnat.pojo.Share
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.experiments.ImagingSession

class ShareExtension implements Extension<Share> {

    Share share

    ShareExtension(Share share) {
        setShare(share)
        share.extension(this)
    }

    void shareSubject(Subject subject) {
        Globals.xnatClient.request(Method.PUT) {
            uri.path = "/data/projects/${subject.project}/subjects/${subject}/projects/${share.destinationProject}"
            uri.query = ['event_reason': 'shared', 'label': share.destinationLabel]

            response.success = {
                println "Setting share of subject '${subject}' to project '${share.destinationProject}' as '${share.destinationLabel}'..."
            }
        }
    }

    void shareSession(ImagingSession session) {
        Globals.xnatClient.request(Method.PUT) {
            uri.path = "/data/projects/${session.primaryProject}/subjects/${session.subject}/experiments/${session}/projects/${share.destinationProject}"
            uri.query = ['event_reason': 'sharing', 'label': share.destinationLabel]

            response.success = { resp, reader ->
                println "Shared session '${session}' from ${session.primaryProject} to ${share.destinationProject} as ${share.destinationLabel}."
            }

            response.failure = { resp, reader ->
                println "Failed to share session '${session}' from ${session.primaryProject} to ${share.destinationProject} as ${share.destinationLabel}. Status code ${resp.statusLine}."
            }
        }
    }

}
