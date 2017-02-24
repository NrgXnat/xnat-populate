package org.nrg.populate.xnat_objects

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import org.nrg.populate.jackson.serializers.SubjectSerializer
import org.nrg.populate.util.Globals
import org.nrg.populate.util.SerializationUtils
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_objects.experiments.EmptySession
import org.nrg.populate.xnat_objects.experiments.Experiment
import org.nrg.populate.xnat_objects.experiments.ImagingSession
import org.nrg.populate.xnat_objects.experiments.NonimagingAssessor
import org.nrg.populate.xnat_objects.experiments.SimpleSession
import org.nrg.populate.xnat_objects.resources.Resource
import org.nrg.populate.xnat_objects.resources.SubjectResource

import static groovyx.net.http.Method.*

@JsonSerialize(using = SubjectSerializer.class)
class Subject {
    private Project project
    private String label
    private String gender
    private int yob
    private int age
    private String handedness
    private int education
    private String race
    private String ethnicity
    private int height
    private int weight
    private String src
    private List<Resource> resources
    private List<Experiment> experiments = new ArrayList<>()
    private List<Share> shares = new ArrayList<>()

    Project getProject() {
        return project
    }

    void setAdditionalValues(Project project) {
        this.project = project
        if (resources != null) {
            resources.each { resource ->
                resource.setProject(project.getId())
                resource.setSubject(label)
                resource.setAdditionalValues(project.getDataPath())
            }
        }
        experiments.each { experiment ->
            experiment.setAdditionalValues(project, this)
        }
    }

    String getLabel() {
        return label
    }

    void setLabel(String label) {
        this.label = label
    }

    String getGender() {
        return gender
    }

    void setGender(String gender) {
        this.gender = gender.toLowerCase()
    }

    int getYob() {
        return yob
    }

    void setYob(int yob) {
        this.yob = yob
    }

    int getAge() {
        return age
    }

    void setAge(int age) {
        this.age = age
    }

    String getHandedness() {
        return handedness
    }

    void setHandedness(String handedness) {
        this.handedness = handedness
    }

    int getEducation() {
        return education
    }

    void setEducation(int education) {
        this.education = education
    }

    String getRace() {
        return race
    }

    void setRace(String race) {
        this.race = race
    }

    String getEthnicity() {
        return ethnicity
    }

    void setEthnicity(String ethnicity) {
        this.ethnicity = ethnicity
    }

    int getHeight() {
        return height
    }

    void setHeight(Object height) {
        this.height = SerializationUtils.readInt(height)
    }

    int getWeight() {
        return weight
    }

    void setWeight(Object weight) {
        this.weight = SerializationUtils.readInt(weight)
    }

    String getSrc() {
        return src
    }

    void setSrc(String src) {
        this.src = src
    }

    List<Resource> getResources() {
        return resources
    }

    void setResources(Map<String, Map> resourceMaps) {
        resources = YamlUtils.deserializeResources(resourceMaps, SubjectResource.class)
    }

    @JsonProperty('sessions')
    void unpackSessions(List<String> sessions) {
        sessions.each { session ->
            final ImagingSession simpleSession = new SimpleSession(session)
            simpleSession.setPrimaryProject(project)
            experiments << simpleSession
        }
    }

    @JsonProperty('assessors')
    void unpackAssessors(List<String> assessors) {
        assessors.each { assessor ->
            final NonimagingAssessor assessorObj = new NonimagingAssessor(assessor)
            assessorObj.setPrimaryProject(project)
            experiments << assessorObj
        }
    }

    @JsonProperty('complexSessions')
    void unpackComplexSessions(Map<String, Map> sessionMaps) {
        sessionMaps.each { label, sessionMap ->
            sessionMap['label'] = label
            ImagingSession session
            if (sessionMap.containsKey('src') && sessionMap['src'] == 'empty') {
                session = SerializationUtils.deserializeObject(sessionMap, EmptySession.class)
            } else {
                session = SerializationUtils.deserializeObject(sessionMap, ImagingSession.class)
            }
            session.setPrimaryProject(project)
            experiments << session
        }
    }

    @JsonProperty('share')
    void unpackShare(Map<String, String> shareMap) {
        shares.addAll(Share.unpack(shareMap))
    }

    List<Share> getShares() {
        return shares
    }

    List<Experiment> getExperiments() {
        return experiments
    }

    void createSubject() {
        createBasicSubject()
        uploadResources()
        shareSubject()
    }

    void createBasicSubject() {
        Globals.xnatClient.request(PUT) {
            uri.path = "/data/projects/${project.id}/subjects/${label}"
            uri.query = SerializationUtils.serializeToMap(owner)

            response.success = {
                println "Subject '${label}' successfully created."
            }

            response.failure = { resp ->
                println "Failed to create subject '${label}' due to ${resp.statusLine}."
            }
        }
    }

    void uploadResources() {
        resources.each { resource ->
            resource.uploadResources()
        }
    }

    void shareSubject() {
        shares.each { share ->
            share.shareSubject(owner)
        }
    }

    String getID() {
        Globals.xnatClient.request(GET) {
            uri.path = "/data/projects/${project.id}/subjects"
            uri.query = ['columns': 'ID,label', 'format': 'json']
        }.ResultSet.Result.find{ it.label == label }.ID
    }
}
