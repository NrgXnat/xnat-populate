package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.populate.util.Globals
import org.nrg.populate.util.XMLUtils
import org.nrg.populate.xnat_objects.extensions.ProjectExtension
import org.nrg.xnat.pojo.experiments.NonimagingAssessor

import static groovyx.net.http.ContentType.XML
import static groovyx.net.http.Method.PUT

class NonimagingAssessorExtension extends SubjectAssessorExtension<NonimagingAssessor> {

    NonimagingAssessorExtension(NonimagingAssessor experiment) {
        super(experiment)
    }

    @Override
    void create() {
        upload()
        uploadResources()
    }

    private void upload() {
        final String xml = XMLUtils.readXML("${(experiment.primaryProject.extension as ProjectExtension).dataPath}/${experiment}.xml")

        Globals.xnatClient.request(PUT) {
            uri.path = "/data/projects/${experiment.primaryProject}/subjects/${experiment.subject}/experiments/${experiment}"
            send(XML, xml)

            response.success = {
                println "Successfully uploaded subject assessor: ${experiment}"
            }

            response.failure = { resp ->
                println "Failed to add subject assesssor ${experiment} due to ${resp.statusLine}."
            }
        }
    }

}
