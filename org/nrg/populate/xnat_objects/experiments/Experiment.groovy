package org.nrg.populate.xnat_objects.experiments

import com.fasterxml.jackson.annotation.JsonProperty
import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.XMLUtils
import org.nrg.populate.xnat_objects.Project
import org.nrg.populate.xnat_objects.Share
import org.nrg.populate.xnat_objects.Subject
import org.nrg.populate.xnat_objects.resources.Resource

import static groovyx.net.http.Method.*

abstract class Experiment {
    protected Project primaryProject
    protected Subject subject
    protected String label
    protected String xsiType
    protected List<Resource> resources = []
    protected String src
    protected Map<String, Map> pipelines
    protected List<SessionAssessor> assessors = []
    protected List<Share> shares = []

    Project getPrimaryProject() {
        return primaryProject
    }

    void setPrimaryProject(Project primaryProject) {
        this.primaryProject = primaryProject
    }

    Subject getSubject() {
        return subject
    }

    void setSubject(Subject subject) {
        this.subject = subject
    }

    String getLabel() {
        return label
    }

    void setLabel(String label) {
        this.label = label
    }

    String getXsiType() {
        return xsiType
    }

    void setXsiType(String xsiType) {
        this.xsiType = xsiType
    }

    List<Resource> getResources() {
        return resources
    }

    abstract void setResources(Map<String, Map> resourceMaps)

    void addResources(List<Resource> resources) {
        this.resources.addAll(resources)
    }

    String getSrc() {
        return src
    }

    void setSrc(String src) {
        this.src = src
    }

    Map<String, Map> getPipelines() {
        return pipelines
    }

    void setPipelines(Map<String, Map> pipelines) {
        this.pipelines = pipelines
    }

    List<SessionAssessor> getAssessors() {
        return assessors
    }

    void setAssessors(List<String> assessors) {
        assessors.each { assessor ->
            this.assessors << new SessionAssessor(assessor)
        }
    }

    List<Share> getShares() {
        return shares
    }

    @JsonProperty('share')
    void setShares(Map<String, String> shareMap) {
        shares.addAll(Share.unpack(shareMap))
    }

    void setAdditionalValues(Project project, Subject subject) {
        primaryProject = project
        this.subject = subject
        resources.each { resource ->
            resource.setProject(project.id)
            resource.setSubject(subject.label)
            resource.setExperiment(label)
            resource.setAdditionalValues(project.dataPath)
        }
        assessors.each { assessor ->
            assessor.setAdditionalValues(project, subject, this as SubjectAssessor)
        }
    }

    protected void uploadResources() {
        resources.each { resource ->
            resource.uploadResources()
        }
    }

    void extractAssessors() {
        List assessorMaps = Globals.xnatClient.request(GET) {
            uri.path = "/data/projects/${primaryProject}/subjects/${subject}/experiments/${label}/assessors"
            uri.query = ['format' : 'json']
        }.ResultSet.Result

        assessorMaps.each { assessor ->
            final String assessorLabel = assessor.label
            XMLUtils.extractExperimentXmlFromXnat("/data/projects/${primaryProject}/subjects/${subject}/experiments/${label}/assessors/${assessorLabel}", PathUtils.exportDir(primaryProject.id).resolve("${assessorLabel}.xml").toFile())
            assessors << new SessionAssessor(assessorLabel)
        }
    }

    abstract void create()

    String toString() {
        label
    }

}
