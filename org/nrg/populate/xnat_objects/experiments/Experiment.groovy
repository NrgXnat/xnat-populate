package org.nrg.populate.xnat_objects.experiments

import com.fasterxml.jackson.annotation.JsonProperty
import org.nrg.populate.xnat_objects.Project
import org.nrg.populate.xnat_objects.Share
import org.nrg.populate.xnat_objects.Subject
import org.nrg.populate.xnat_objects.resources.Resource

abstract class Experiment {
    protected Project primaryProject
    protected Subject subject
    protected String label
    protected String xsiType
    protected List<Resource> resources = new ArrayList<>()
    protected String src
    protected Map<String, Map> pipelines
    protected List<SessionAssessor> assessors = new ArrayList<>()
    protected List<Share> shares = new ArrayList<>()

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
        assessors.clear()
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

    abstract void create()
}
