package org.nrg.populate.xnat_objects

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import org.nrg.populate.xnat_collections.Pipelines
import org.nrg.populate.enums.Accessibility
import org.nrg.populate.jackson.serializers.ProjectSerializer
import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.SerializationUtils
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_collections.Users
import org.nrg.populate.xnat_objects.resources.ProjectResource
import org.nrg.populate.xnat_objects.resources.Resource
import org.nrg.populate.xnat_objects.resources.SubjectResource

import static groovyx.net.http.Method.*

@JsonSerialize(using = ProjectSerializer.class)
class Project {
    private String id
    private String src
    private String dataPath
    private String runningTitle
    private String title
    private String keywords
    private String description
    private List<Subject> subjects = []
    private List<String> owners = []
    private List<String> members = []
    private List<String> collaborators = []
    private Investigator pi
    private List<Investigator> investigators = []
    private Anonymization anonymization
    private List<Resource> projectResources = []
    private Map<String, Map<String, String>> pipelineMaps
    private List<Pipeline> pipelines = []
    private Accessibility accessibility = Accessibility.PRIVATE
    // TODO: secondarySubjects

    String getId() {
        return id
    }

    void setId(String id) {
        this.id = id
        if (dataPath == null) dataPath = PathUtils.defaultPathForData(id)
    }

    String getSrc() {
        return src
    }

    void setSrc(String src) {
        this.src = src
    }

    String getDataPath() {
        return dataPath
    }

    void setDataPath(String dataPath) {
        this.dataPath = dataPath
    }

    String getRunningTitle() {
        return runningTitle
    }

    void setRunningTitle(String runningTitle) {
        this.runningTitle = runningTitle
    }

    String getTitle() {
        return title
    }

    void setTitle(String title) {
        this.title = title
    }

    String getKeywords() {
        return keywords
    }

    void setKeywords(String keywords) {
        this.keywords = keywords
    }

    String getDescription() {
        return description
    }

    void setDescription(String description) {
        this.description = description
    }

    List<Subject> getSubjects() {
        return subjects
    }

    void setSubjects(Map<String, Map> subjectMaps) {
        subjects = SerializationUtils.deserializeMapList(subjectMaps, 'label', Subject.class)
    }

    List<String> getOwners() {
        return owners
    }

    void setOwners(List<String> owners) {
        this.owners = owners
    }

    List<String> getMembers() {
        return members
    }

    void setMembers(List<String> members) {
        this.members = members
    }

    List<String> getCollaborators() {
        return collaborators
    }

    void setCollaborators(List<String> collaborators) {
        this.collaborators = collaborators
    }

    @JsonProperty("users")
    private void unpackUsers(Map<String, String[]> users) {
        if (users['owners'] != null) setOwners(users['owners'].toList())
        if (users['members'] != null) setMembers(users['members'].toList())
        if (users['collaborators'] != null) setCollaborators(users['collaborators'].toList())
    }

    Investigator getPi() {
        return pi
    }

    void setPi(Investigator pi) {
        this.pi = pi
    }

    List<Investigator> getInvestigators() {
        return investigators
    }

    void setInvestigators(Investigator[] investigators) {
        this.investigators = (investigators != null) ? investigators.toList() : []
    }

    Anonymization getAnonymization() {
        return anonymization
    }

    @JsonProperty("anon")
    void setAnonymization(Map<String, String> anon) {
        anonymization = new Anonymization(anon)
    }

    List<Resource> getProjectResources() {
        return projectResources
    }

    @JsonProperty("resources")
    void unpackResources(Map<String, Map> resourceMaps) {
        projectResources = YamlUtils.deserializeResources(resourceMaps, ProjectResource.class)
    }

    List<Pipeline> getPipelines() {
        return pipelines
    }

    void setPipelines(Map<String, Map> maps) {
        pipelineMaps = maps ?: [:]
    }

    void readPipelines() {
        pipelineMaps.each { key, value ->
            final Pipeline pipeline = (Pipelines.has(key)) ? Pipelines.getPipeline(key) : YamlUtils.deserializePipeline(key)
            if (value != null) pipeline.putAll(value)
            pipeline.put('project', id)
            pipelines << pipeline
        }
    }

    Accessibility getAccessibility() {
        return accessibility
    }

    void setAccessibility(String accessibility) {
        this.accessibility = Accessibility.get(accessibility)
    }

    @JsonProperty('secondary_ID')
    void extractSecondaryId(String secondaryId) {
        setRunningTitle(secondaryId)
    }

    @JsonProperty('name')
    void extractName(String name) {
        setTitle(name)
    }

    void setAdditionalValues() {
        if (projectResources != null) {
            projectResources.each { resource ->
                resource.setProject(id)
                resource.setAdditionalValues(dataPath)
            }
        }
        if (subjects != null) {
            subjects.each { subject ->
                subject.setAdditionalValues(this)
            }
        }
    }

    void createProject() {
        sendBasicProject()
        addUsers()
        setupAnon()
        setupPipelines()
        uploadResources()
    }

    private void sendBasicProject() {
        Globals.xnatClient.request(PUT) {
            uri.path = "/data/projects/${id}"
            uri.query = SerializationUtils.serializeToMap(owner) // owner is the project object from the scope of the closure

            response.success = { resp, reader ->
                println "Project '${id}' successfully created"
            }

            response.failure = { resp ->
                println "Failed to create project '${id}' due to ${resp.statusLine}."
            }
        }
    }

    private void addUsers() {
        owners.each { owner ->
            if (Users.exists(owner)) {
                Users.addUserToGroup(owner, "${id}_owner")
            } else {
                println "User ${owner} was specified to be added to project ${id}, but the user does not exist and the secure-users setting is enabled. Skipping user..."
            }
        }

        members.each { member ->
            if (Users.exists(member)) {
                Users.addUserToGroup(member, "${id}_member")
            } else {
                println "User ${member} was specified to be added to project ${id}, but the user does not exist and the secure-users setting is enabled. Skipping user..."
            }
        }

        collaborators.each { collaborator ->
            if (Users.exists(collaborator)) {
                Users.addUserToGroup(collaborator, "${id}_collaborator")
            } else {
                println "User ${collaborator} was specified to be added to project ${id}, but the user does not exist and the secure-users setting is enabled. Skipping user..."
            }
        }
    }

    private void setupAnon() {
        if (anonymization != null) {
            anonymization.uploadToProject(id)
        }
    }

    private void setupPipelines() {
        readPipelines()
        pipelines.each { pipeline ->
            Pipelines.addToProject(pipeline)
        }
    }

    private void uploadResources() {
        projectResources.each { resource ->
            resource.uploadResources()
        }
    }

    // extraction (from XNAT) methods:

    static Project extractProject(String projectId) {
        final Project project = extractProjectFields(projectId)
        project.extractAccessibility()
        project.extractUsers()
        project.extractResources()
        project.extractSubjects()
        // TODO: anonymization?
        project
    }

    private static Project extractProjectFields(String projectId) {
        final Map projectResponse = Globals.xnatClient.request(GET) {
            uri.path = "/data/projects/${projectId}"
            uri.query = ['format' : 'json']
        } as Map
        final Project project = SerializationUtils.deserializeObject(projectResponse.items.data_fields.get(0), Project.class, false)
        project.extractInvestigators(projectResponse)
        project
    }

    private void extractInvestigators(Map projectResponse) {
        final List<Map> children = projectResponse.items.children.get(0)

        Map investigatorResp = children.find { it['field'] == 'investigators/investigator' }
        if (investigatorResp != null) {
            investigatorResp.items.each { investigator ->
                investigators << SerializationUtils.deserializeObject(investigator.data_fields, Investigator.class, false)
            }
        }

        Map piMap = children.find { it['field'] == 'PI' }
        if (piMap != null) {
            pi = SerializationUtils.deserializeObject(piMap.items.get(0).data_fields, Investigator.class, false)
        }
    }

    private void extractAccessibility() {
        Globals.xnatClient.request(GET) {
            uri.path = "/data/projects/${id}/accessibility"

            response.success = { resp, reader ->
                setAccessibility((reader as InputStreamReader).getText())
            }

            response.failure = { resp, reader ->
                println "Could not extract accessibility for project ${id} due to ${resp}."
            }
        }
    }

    private void extractUsers() {
        Map userList = Globals.xnatClient.request(GET) {
            uri.path = "/data/projects/${id}/users"
            uri.query = ['format' : 'json']
        } as Map

        userList.ResultSet.Result.each { userMap ->
            final String user = userMap['login'] as String
            switch (userMap['GROUP_ID']) {
                case "${id}_owner":
                    owners << user
                    break
                case "${id}_member":
                    members << user
                    break
                case "${id}_collaborator":
                    collaborators << user
                    break
                default:
                    println "Unknown group name: ${userMap['GROUP_ID']}"
            }
        }
    }

    private void extractResources() {
        final Resource dummyResource = new ProjectResource()
        dummyResource.setProject(id)
        projectResources.addAll(dummyResource.extractResources())
    }

    private void extractSubjects() {
        List subjectList = Globals.xnatClient.request(GET) {
            uri.path = "/data/projects/${id}/subjects"
            uri.query = ['format' : 'json', 'columns' : 'label,project,gender,handedness,education,race,ethnicity,group,yob,dob,age,height,weight']
        }.ResultSet.Result

        subjectList = subjectList.findAll { it.project == id }
        subjectList.each { subject ->
            (subject as Map).remove('project')
        }

        subjects = SerializationUtils.deserializeList(subjectList, Subject.class, false)
        setAdditionalValues()
        subjects.each { subject ->
            final Resource dummyResource = new SubjectResource()
            dummyResource.setProject(id)
            dummyResource.setSubject(subject.label)
            subject.addResources(dummyResource.extractResources())
            subject.extractExperiments()
        }
        // TODO: experiments, shares
    }

    String toString() {
        id
    }

}