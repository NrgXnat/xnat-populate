package org.nrg.populate.xnat_objects.extensions.experiments

import groovyx.net.http.Method
import org.nrg.populate.util.Globals
import org.nrg.populate.util.SerializationUtils
import org.nrg.populate.xnat_objects.extensions.ProjectExtension
import org.nrg.populate.xnat_objects.extensions.ResourceExtension
import org.nrg.xnat.Extension
import org.nrg.xnat.pojo.experiments.ImagingSession
import org.nrg.xnat.pojo.experiments.Scan

class ScanExtension implements Extension<Scan> {

    Scan scan

    ScanExtension(Scan scan) {
        setScan(scan)
        scan.extension(this)
    }

    void setAdditionalValues(ImagingSession session) {
        scan.session = session
        scan.scanResources.each { resource ->
            resource.setProject(session.primaryProject)
            resource.setSubject(session.subject)
            resource.setSubjectAssessor(session)
            resource.setScan(scan)
            (resource.extension as ResourceExtension).setAdditionalValues((session.primaryProject.extension as ProjectExtension).dataPath)
        }
    }

    void addScan() {
        upload()
        uploadResources()
    }

    private void upload() {
        Globals.xnatClient.request(Method.PUT) {
            uri.path = "/data/projects/${scan.session.primaryProject}/subjects/${scan.session.subject}/experiments/${scan.session}/scans/${scan.id}"
            uri.query = SerializationUtils.serializeToMap(scan)

            response.success = {
                println "Added/updated scan ${scan.id} on session ${scan.session}..."
            }

            response.failure = { resp ->
                println "Could not add/update scan ${scan.id} on session ${scan.session} due to ${resp.statusLine}"
            }
        }
    }

    private void uploadResources() {
        scan.scanResources.each { resource ->
            (resource.extension as ResourceExtension).uploadResources()
        }
    }

    static boolean scanIsSimple(Map scanResponse) {
        final List<Map> scanResources = findResourceRepresentation(scanResponse)
        scanResources.any { ['DICOM', 'secondary'].contains(it.label) } && !scanResources.any { !['DICOM', 'secondary', 'SNAPSHOTS'].contains(it.label) } // simple scan must have DICOM or secondary resources, and can only have DICOM, secondary, or SNAPSHOTS resources
    }

    static boolean scanHasResource(Map scanResponse, String resource) {
        final List<Map> scanResources = findResourceRepresentation(scanResponse)
        scanResources.any { it.label == resource }
    }

    static List findResourceRepresentation(Map scanResponse) {
        scanResponse.children.items.collect { it.data_fields }.get(0)
    }
}
