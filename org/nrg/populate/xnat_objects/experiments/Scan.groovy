package org.nrg.populate.xnat_objects.experiments

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import groovyx.net.http.Method
import org.nrg.populate.jackson.serializers.ScanSerializer
import org.nrg.populate.util.Globals
import org.nrg.populate.util.SerializationUtils
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_objects.resources.Resource
import org.nrg.populate.xnat_objects.resources.ScanResource

@JsonSerialize(using = ScanSerializer.class)
class Scan {

    private ImagingSession session
    private String id
    private String xsiType
    private String seriesDescription
    private String type
    private String note
    private String quality = 'usable'
    private List<Resource> scanResources = new ArrayList<>()

    ImagingSession getSession() {
        return session
    }

    void setSession(ImagingSession session) {
        this.session = session
    }

    String getId() {
        return id
    }

    void setId(String id) {
        this.id = id
    }

    String getXsiType() {
        return xsiType
    }

    void setXsiType(String xsiType) {
        this.xsiType = xsiType
    }

    String getSeriesDescription() {
        return seriesDescription
    }

    void setSeriesDescription(String seriesDescription) {
        this.seriesDescription = seriesDescription
    }

    String getType() {
        return type
    }

    void setType(String type) {
        this.type = type
    }

    String getNote() {
        return note
    }

    void setNote(String note) {
        this.note = note
    }

    String getQuality() {
        return quality
    }

    void setQuality(String quality) {
        this.quality = quality
    }

    List<Resource> getScanResources() {
        return scanResources
    }

    @JsonProperty('resources')
    void setScanResources(Map<String, Map> scanResourceMaps) {
        scanResources = YamlUtils.deserializeResources(scanResourceMaps, ScanResource.class)
    }

    void addResources(List<Resource> resourceList) {
        scanResources.addAll(resourceList)
    }

    void setAdditionalValues(ImagingSession session) {
        this.session = session
        scanResources.each { resource ->
            resource.setProject(session.primaryProject.id)
            resource.setSubject(session.subject.label)
            resource.setExperiment(session.label)
            resource.setScan(id)
            resource.setAdditionalValues(session.primaryProject.dataPath)
        }
    }

    void addScan() {
        upload()
        uploadResources()
    }

    private void upload() {
        Globals.xnatClient.request(Method.PUT) {
            uri.path = "/data/projects/${session.primaryProject.id}/subjects/${session.subject.label}/experiments/${session.label}/scans/${id}"
            uri.query = SerializationUtils.serializeToMap(owner)

            response.success = {
                println "Added/updated scan ${id} on session ${session.label}..."
            }

            response.failure = { resp ->
                println "Could not add/update scan ${id} on session ${session.label} due to ${resp.statusLine}"
            }
        }
    }

    private void uploadResources() {
        scanResources.each { resource ->
            resource.uploadResources()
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
