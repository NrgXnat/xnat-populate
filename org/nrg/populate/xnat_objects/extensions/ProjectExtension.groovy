package org.nrg.populate.xnat_objects.extensions

import org.nrg.populate.util.Globals
import org.nrg.populate.util.SerializationUtils
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_collections.Investigators
import org.nrg.populate.xnat_collections.Pipelines
import org.nrg.populate.xnat_objects.Pipeline
import org.nrg.xnat.Extension
import org.nrg.xnat.pojo.AnonScript
import org.nrg.xnat.pojo.Investigator
import org.nrg.xnat.pojo.Project
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.User
import org.nrg.xnat.pojo.resources.ProjectResource
import org.nrg.xnat.pojo.resources.Resource
import org.nrg.xnat.pojo.resources.SubjectResource
import org.nrg.xnat.util.ListUtils

import static groovyx.net.http.Method.*

class ProjectExtension implements Extension<Project> {

    Project project
    String src
    String dataPath
    AnonScript anonScript
    // TODO: secondarySubjects

    private Map<String, Map<String, String>> pipelineMaps = [:]
    private final List<Pipeline> pipelines = []
    private final List<String> pluginDependencies = []

    ProjectExtension(Project project) {
        setProject(project)
        project.extension(this)
    }

    Map<String, Map<String, String>> getPipelineMaps() {
        return pipelineMaps
    }

    void setPipelineMaps(Map<String, Map<String, String>> pipelineMaps) {
        if (pipelineMaps != null) this.pipelineMaps = pipelineMaps
    }

    List<Pipeline> getPipelines() {
        return pipelines
    }

    void setPipelines(List<Pipeline> pipelines) {
        ListUtils.copyInto(pipelines, this.pipelines)
    }

    List<String> getPluginDependencies() {
        return pluginDependencies
    }

    void setPluginDependencies(List<String> pluginDependencies) {
        ListUtils.copyInto(pluginDependencies, this.pluginDependencies)
    }

    boolean hasPluginDependencies() {
        !pluginDependencies.isEmpty()
    }

    void readPipelines() {
        pipelineMaps.each { key, value ->
            final Pipeline pipeline = (Pipelines.has(key)) ? Pipelines.getPipeline(key) : YamlUtils.deserializePipeline(key)
            if (value != null) pipeline.putAll(value)
            pipeline.put('project', project.id)
            pipelines << pipeline
        }
    }

    void setAdditionalValues() {
        if (project.projectResources != null) {
            project.projectResources.each { resource ->
                resource.setProject(project)
                (resource.extension as ResourceExtension).setAdditionalValues(dataPath)
            }
        }
        if (project.subjects != null) {
            project.subjects.each { subject ->
                (subject.extension as SubjectExtension).setAdditionalValues(project)
            }
        }
        if (project.secondarySubjects != null) {
            project.secondarySubjects.each { subject ->
                (subject.extension as SubjectExtension).setAdditionalValues(project)
            }
        }
    }

    void createProject() {
        lookupInvestigators()
        sendBasicProject()
        addUsers()
        setupAnon()
        setupPipelines()
        uploadResources()
    }

    private void lookupInvestigators() {
        final List<Investigator> investigators = project.investigators
        if (project.pi != null) investigators << project.pi

        investigators.each { investigator ->
            investigator.xnatInvestigatordataId = Investigators.getId(investigator)
        }
    }

    private void sendBasicProject() {
        Globals.xnatClient.request(PUT) {
            uri.path = "data/projects/${project}"
            uri.query = SerializationUtils.serializeToMap(project)

            response.success = { resp, reader ->
                println "Project '${project}' successfully created"
            }

            response.failure = { resp ->
                println "Failed to create project '${project}' due to ${resp.statusLine}."
            }
        }
    }

    private void addUsers() {
        (project.owners + project.members + project.collaborators).each { user ->
            final UserExtension userExtension = user.extension as UserExtension
            final String projectGroup

            if (userExtension.exists()) {
                if (project.owners.contains(user)) {
                    projectGroup = "${project}_owner"
                } else if (project.members.contains(user)) {
                    projectGroup = "${project}_member"
                } else if (project.collaborators.contains(user)) {
                    projectGroup = "${project}_collaborator"
                } else {
                    projectGroup = null
                    println "Unknown user object (this is really weird.)"
                }

                userExtension.addToGroup(projectGroup)
            }
        }
    }

    private void setupAnon() {
        if (anonScript != null) {
            (anonScript.extension as ScriptExtension).uploadToProject(project.id)
        }
    }

    private void setupPipelines() {
        readPipelines()
        pipelines.each { pipeline ->
            pipeline.addToProject()
        }
    }

    private void uploadResources() {
        project.projectResources.each { resource ->
            (resource.extension as ResourceExtension).uploadResources()
        }
    }

    // extraction (from XNAT) methods:

    static Project extractProject(String projectId) {
        final Project project = extractProjectFields(projectId)
        final ProjectExtension extension = project.extension as ProjectExtension
        extension.extractAccessibility()
        extension.extractUsers()
        extension.extractResources()
        extension.extractSubjects()
        // TODO: anonScript?
        project
    }

    private static Project extractProjectFields(String projectId) {
        final Map projectResponse = Globals.xnatClient.request(GET) {
            uri.path = "data/projects/${projectId}"
            uri.query = ['format' : 'json']
        } as Map
        final List<Map> projectChildren = projectResponse.items.children.get(0)

        final Project project = SerializationUtils.deserializeObject(projectResponse.items.data_fields.get(0), Project, Globals.LOOSE_XNAT_REST_READER)
        (project.extension as ProjectExtension).extractAliases(projectChildren)
        (project.extension as ProjectExtension).extractInvestigators(projectChildren)
        project.id(projectId)
    }

    void extractAliases(List<Map> children) {
        Map aliasResp = children.find { it['field'] == 'aliases/alias' }
        if (aliasResp != null) {
            project.setAliases(aliasResp.items.collect { aliasEntry ->
                aliasEntry.data_fields.alias
            })
        }
    }

    void extractInvestigators(List<Map> children) {
        Map investigatorResp = children.find { it['field'] == 'investigators/investigator' }
        if (investigatorResp != null) {
            investigatorResp.items.each { investigator ->
                project.investigators << SerializationUtils.deserializeObject(investigator.data_fields, Investigator, Globals.LOOSE_XNAT_REST_READER)
            }
        }

        Map piMap = children.find { it['field'] == 'PI' }
        if (piMap != null) {
            project.pi = SerializationUtils.deserializeObject(piMap.items.get(0).data_fields, Investigator.class, Globals.LOOSE_XNAT_REST_READER)
        }
    }

    private void extractAccessibility() {
        Globals.xnatClient.request(GET) {
            uri.path = "data/projects/${project}/accessibility"

            response.success = { resp, reader ->
                project.setAccessibility((reader as InputStreamReader).getText())
            }

            response.failure = { resp, reader ->
                println "Could not extract accessibility for project ${project} due to ${resp}."
            }
        }
    }

    private void extractUsers() {
        Map userList = Globals.xnatClient.request(GET) {
            uri.path = "data/projects/${project}/users"
            uri.query = ['format' : 'json']
        } as Map

        userList.ResultSet.Result.each { userMap ->
            final User user = new User(userMap['login'] as String)
            final UserExtension userExtension = new UserExtension(user)

            switch (userMap['GROUP_ID']) {
                case "${project}_owner":
                    project.owners << user
                    break
                case "${project}_member":
                    project.members << user
                    break
                case "${project}_collaborator":
                    project.collaborators << user
                    break
                default:
                    println "Unknown group name: ${userMap['GROUP_ID']}"
            }
        }
    }

    private void extractResources() {
        final Resource dummyResource = new ProjectResource()
        final ResourceExtension dummyExtension = new ResourceExtension(dummyResource)
        dummyResource.setProject(project)
        project.projectResources.addAll((dummyResource.extension as ResourceExtension).extractResources())
    }

    private void extractSubjects() {
        List subjectList = Globals.xnatClient.request(GET) {
            uri.path = "data/projects/${project}/subjects"
            uri.query = ['format' : 'json', 'columns' : 'label,project,gender,handedness,education,race,ethnicity,group,yob,dob,age,height,weight,src']
        }.ResultSet.Result

        subjectList = subjectList.findAll { it.project == project.id }
        subjectList.each { subject ->
            (subject as Map).remove('project')
        }

        project.subjects(SerializationUtils.deserializeList(subjectList, Subject, Globals.LOOSE_XNAT_REST_READER))
        setAdditionalValues()
        project.subjects.each { subject ->
            final Resource dummyResource = new SubjectResource(project, subject, 'dummy')
            final ResourceExtension dummyExtension = new ResourceExtension(dummyResource)
            subject.setResources((dummyResource.extension as ResourceExtension).extractResources())
            (subject.extension as SubjectExtension).extractExperiments()
        }
        // TODO: shares
    }

}
