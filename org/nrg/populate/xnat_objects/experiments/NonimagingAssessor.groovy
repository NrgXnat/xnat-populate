package org.nrg.populate.xnat_objects.experiments

import org.nrg.populate.util.Globals
import org.nrg.populate.util.XMLUtils

import static groovyx.net.http.ContentType.*
import static groovyx.net.http.Method.*

class NonimagingAssessor extends SubjectAssessor {

    NonimagingAssessor(String label) {
        this.label = label
    }

    NonimagingAssessor() {}

    @Override
    void create() {
        upload()
        uploadResources()
    }

    private void upload() {
        final String xml = XMLUtils.readXML("${primaryProject.dataPath}/${label}.xml")

        Globals.xnatClient.request(PUT) {
            uri.path = "/data/projects/${primaryProject.id}/subjects/${subject.label}/experiments/${label}"
            send(XML, xml)

            response.success = {
                println "Successfully uploaded subject assessor: ${label}"
            }

            response.failure = { resp ->
                println "Failed to add subject assesssor ${label} due to ${resp.statusLine}."
            }
        }
    }

}
