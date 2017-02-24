package org.nrg.populate.xnat_objects.experiments

import com.fasterxml.jackson.annotation.JsonProperty
import groovyx.net.http.Method
import org.nrg.populate.util.Globals
import org.nrg.populate.util.SerializationUtils
import org.nrg.populate.xnat_objects.Project
import org.nrg.populate.xnat_objects.Subject
import org.nrg.populate.xnat_objects.experiments.SessionAssessor

class ImagingSession extends SubjectAssessor {

    protected List<Scan> scans = new ArrayList<>()

    ImagingSession(String label) {
        this.label = label
    }

    ImagingSession() {}

    List<Scan> getScans() {
        return scans
    }

    @JsonProperty('scans')
    void unpackScans(Map<String, Map> scanMaps) {
        scans.addAll(SerializationUtils.deserializeMapList(scanMaps, 'id', Scan.class))
    }

    @Override
    void setAdditionalValues(Project project, Subject subject) {
        super.setAdditionalValues(project, subject)
        scans.each { scan ->
            scan.setAdditionalValues(owner)
        }
    }

    @Override
    void create() {
        uploadSession()
        addScans()
        uploadResources()
        createAssessors()
        runPipelines()
        shareSession()
    }

    protected void uploadSession() {
        final String sessionPath = (src == null) ? "${primaryProject.dataPath}/${label}.zip" : src
        Globals.xnatClient.request(Method.POST) {
            final File zip = new File(sessionPath)
            uri.path = '/data/services/import'
            uri.query = ['dest': '/archive', 'PROJECT_ID': primaryProject.id, 'inbody': true]
            send("application/zip", zip)

            response.success = { resp, reader ->
                println "Imaging session '${label}' successfully created"
            }

            response.failure = { resp ->
                println "Failed to create session '${label}' due to ${resp.statusLine}."
            }
        }
    }

    protected void addScans() {
        scans.each { scan ->
            scan.addScan()
        }
    }

    protected void shareSession() {
        shares.each { share ->
            share.shareSession(owner)
        }
    }

    protected void runPipelines() {
        pipelines.each { pipeline, params ->
            final Map pipelineParams = getDefaultPipelineParams()
            pipelineParams.putAll(params)

            Globals.xnatClient.request(Method.POST) {
                uri.path = "/data/projects/${primaryProject.id}/pipelines/${pipeline}/experiments/${label}"
                uri.query = pipelineParams

                response.success = {
                    println "Successfully launched pipeline ${pipeline} for session '${label}'."
                }

                response.failure = { resp ->
                    println "Could not launch pipeline ${pipeline} for session '${label}' due to ${resp.statusLine}."
                }
            }
        }
    }

    protected void createAssessors() {
        assessors.each { assessor ->
            assessor.create()
        }
    }

    Map getDefaultPipelineParams() {
        ['project': primaryProject.id, 'subject' : subject.getID(), 'xnat_id' : getID(), 'sessionId' : label]
    }

}
