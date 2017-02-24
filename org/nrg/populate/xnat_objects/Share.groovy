package org.nrg.populate.xnat_objects

import groovyx.net.http.Method
import org.nrg.populate.util.Globals
import org.nrg.populate.xnat_objects.experiments.ImagingSession

class Share {
    private String destinationProject
    private String destinationLabel

    Share(String project, String label) {
        destinationProject = project
        destinationLabel = label
    }

    static List<Share> unpack(Map<String, String> shares) {
        final List<Share> shareList = new ArrayList<>()
        shares.each { project, label ->
            shareList.add(new Share(project, label))
        }
        shareList
    }

    void shareSubject(Subject subject) {
        Globals.xnatClient.request(Method.PUT) {
            uri.path = "/data/projects/${subject.project.id}/subjects/${subject.label}/projects/${destinationProject}"
            uri.query = ['event_reason': 'shared', 'label': destinationLabel]

            response.success = {
                println "Setting share of subject '${subject.label}' to project '${destinationProject}' as '${destinationLabel}'..."
            }
        }
    }

    void shareSession(ImagingSession session) {
        Globals.xnatClient.request(Method.PUT) {
            uri.path = "/data/projects/${session.primaryProject.id}/subjects/${session.subject}/experiments/${session.label}/projects/${destinationProject}"
            uri.query = ['event_reason': 'sharing', 'label': destinationLabel]

            response.success = { resp, reader ->
                println "Shared session '${session.label}' from ${session.primaryProject.id} to ${destinationProject} as ${destinationLabel}."
            }

            response.failure = { resp, reader ->
                println "Failed to share session '${session.label}' from ${session.primaryProject.id} to ${destinationProject} as ${destinationLabel}. Status code ${resp.statusLine}."
            }
        }
    }
}
