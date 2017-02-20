package org.nrg.populate.xnat_objects.resources

import org.apache.http.entity.mime.MultipartEntity
import org.apache.http.entity.mime.content.FileBody
import org.nrg.populate.util.Globals

import static groovyx.net.http.Method.*

abstract class Resource {
    protected String project, subject, experiment, scan, assessor
    protected String path
    protected String folder
    protected String[] files
    protected boolean unzip = false

    protected abstract String resourceUrl()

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

    protected void uploadFile(String file) {
        Globals.xnatClient.request(PUT) {
            uri.path = "${resourceUrl()}/resources/${folder}/files"
            uri.query = ['extract': unzip]

            requestContentType: 'multipart/form-data'

            MultipartEntity entity = new MultipartEntity()
            entity.addPart('content', new FileBody(new File("${path}/${file}")))
            it.entity = entity

            response.success = { resp ->
                println "Uploaded file '${file}' to resource folder '${folder}'..."
            }

            response.failure = { resp ->
                println "Could not create '${file}' due to ${resp.statusLine}..."
            }
        }
    }

    void uploadResources() {
        createResourceFolder()
        files.each { file ->
            uploadFile(file)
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

    String[] getFiles() {
        return files
    }

    void setFiles(String[] files) {
        this.files = files
    }

    boolean getUnzip() {
        return unzip
    }

    void setUnzip(boolean unzip) {
        this.unzip = unzip
    }
}