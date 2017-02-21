package org.nrg.populate.xnat_objects.resources

import com.fasterxml.jackson.annotation.JsonProperty
import org.nrg.populate.util.Globals
import org.nrg.populate.util.SerializationUtils

import static groovyx.net.http.Method.*

abstract class Resource {
    protected String project, subject, experiment, scan, assessor
    protected String path
    protected String folder
    protected List<ResourceFile> resourceFiles = new ArrayList<>()
    protected boolean unzip = false

    abstract String resourceUrl()

    protected void createResourceFolder() {
        Globals.xnatClient.request(PUT) {
            uri.path = "${resourceUrl()}/resources/${folder}"

            response.success = { resp ->
                println "Resource folder ${folder} created..."
            }

            response.failure = { resp ->
                println "Could not create resource folder ${folder} due to ${resp.statusLine}..."
            }
        }
    }

    void uploadResources() {
        createResourceFolder()
        resourceFiles.each { file ->
            file.upload()
        }
    }

    String getProject() {
        return project
    }

    void setProject(String project) {
        this.project = project
    }

    String getSubject() {
        return subject
    }

    void setSubject(String subject) {
        this.subject = subject
    }

    String getExperiment() {
        return experiment
    }

    void setExperiment(String experiment) {
        this.experiment = experiment
    }

    String getScan() {
        return scan
    }

    void setScan(String scan) {
        this.scan = scan
    }

    String getAssessor() {
        return assessor
    }

    void setAssessor(String assessor) {
        this.assessor = assessor
    }

    String getPath() {
        return path
    }

    void setPath(String path) {
        this.path = path
    }

    String getFolder() {
        return folder
    }

    void setFolder(String folder) {
        this.folder = folder
    }

    List<ResourceFile> getResourceFiles() {
        return resourceFiles
    }

    @JsonProperty('files')
    void setResourceFiles(String[] files) {
        files.each { file ->
            resourceFiles << new ResourceFile(file)
        }
    }

    @JsonProperty('complexFiles')
    void extractComplexFiles(Map<String, Map> fileMaps) {
        resourceFiles.addAll(SerializationUtils.deserializeMapList(fileMaps, 'name', ResourceFile.class))
    }

    boolean getUnzip() {
        return unzip
    }

    void setUnzip(boolean unzip) {
        this.unzip = unzip
    }

    void setAdditionalValues(String path) {
        setPath(path)
        resourceFiles.each { file ->
            file.setResourceFolder(this)
        }
    }
}