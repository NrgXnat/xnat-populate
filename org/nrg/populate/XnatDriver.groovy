package org.nrg.populate

import groovyx.net.http.HTTPBuilder
import org.nrg.populate.util.Globals
import org.nrg.populate.xnat_collections.Investigators
import org.nrg.populate.xnat_collections.Users
import org.nrg.populate.xnat_objects.PluginRegistry
import org.nrg.populate.xnat_objects.XnatPlugin
import org.nrg.populate.xnat_objects.extensions.InvestigatorExtension
import org.nrg.populate.xnat_objects.extensions.ProjectExtension
import org.nrg.populate.xnat_objects.extensions.SubjectExtension
import org.nrg.populate.xnat_objects.extensions.experiments.ExperimentExtension
import org.nrg.xnat.pojo.Investigator
import org.nrg.xnat.pojo.Project

import static groovyx.net.http.ContentType.*
import static groovyx.net.http.Method.*

class XnatDriver {
    private final HTTPBuilder restClient
    private final List<Project> projects
    private final boolean skipUserCreation

    XnatDriver(String username, String password, String url, boolean insecure, boolean skipUserCreation, boolean preemptive) {
        restClient = RestManager.buildClient(username, password, url, insecure, preemptive)
        Globals.xnatClient = restClient
        this.skipUserCreation = skipUserCreation
        projects = Globals.projects
    }

    void initialize() {
        restClient.request(GET) {
            uri.path = 'xapi/siteConfig/initialized'

            response.success = { resp, reader ->
                if (resp.statusLine.statusCode == 200 && reader) {
                    println "XNAT instance has been initialized previously"
                } else {
                    postInit()
                }
            }

            response.failure = { resp ->
                println "Initialization check call failed due to ${resp.statusLine}. Site doesn't seem to be working..."
                System.exit(1)
            }
        }
    }

    void postInit() {
        restClient.request(POST, JSON) {
            uri.path = 'xapi/siteConfig'
            body = ['initialized': true, 'siteUrl': restClient.getUri().toString()]

            response.success = { resp ->
                assert resp.statusLine.statusCode == 200
                println "XNAT site initialized..."
            }

            response.failure = { resp ->
                println "Could not initialize XNAT server due to ${resp.statusLine}..."
                System.exit(2)
            }
        }
    }

    void checkPlugins() {
        if (projects.any { (it.extension as ProjectExtension).hasPluginDependencies() } ) {
            final Set<String> installedPlugins = restClient.request(GET, JSON) {
                uri.path = 'xapi/plugins'
            }.keySet()

            final List<Project> unsupportedProjects = []
            final Set<String> missing = []

            projects.findAll { (it.extension as ProjectExtension).hasPluginDependencies() }.each { project ->
                final Set<String> projectRequirements = (project.extension as ProjectExtension).pluginDependencies.toSet()
                if (installedPlugins.containsAll(projectRequirements)) {
                    println "XNAT plugin requirements for project ${project} are all satisfied..."
                } else {
                    final Set<String> missingPlugins = projectRequirements - installedPlugins
                    println "XNAT plugin requirements are not satisfied for project ${project}. This project will NOT be uploaded. Missing plugins: ${missingPlugins}."
                    missing.addAll(missingPlugins)
                    unsupportedProjects << project
                }
            }

            missing.each { plugin ->
                final XnatPlugin xnatPlugin = PluginRegistry.lookupPlugin(plugin)
                if (xnatPlugin == null) {
                    println "Unfortunately, I'm not familiar with the ${plugin} plugin, so I can't tell you where you can find it."
                } else {
                    if (xnatPlugin.mavenArtifactId != null && xnatPlugin.mavenGroupId) {
                        println "You may be able to find the ${plugin} plugin on the XNAT maven server (${PluginRegistry.XNAT_MAVEN_SERVER}) under the group ${xnatPlugin.mavenGroupId} and artifact ID ${xnatPlugin.mavenArtifactId}."
                    }
                    if (xnatPlugin.sourceUrl != null) {
                        println "You may be able to find the source for the ${plugin} plugin at: ${xnatPlugin.sourceUrl}."
                    }
                }
            }

            projects.removeAll(unsupportedProjects)
        } else {
            println 'None of the XNAT projects selected require XNAT plugins. Skipping plugin checks...'
        }
    }

    void fresh() {
        println 'Deleting existing project data...'
        def existingProjects = restClient.request(GET, JSON) {
            uri.path = 'data/projects'
        }
        for (String id in existingProjects.ResultSet.Result.ID) {
            if (projects.any {it.id == id}) {
                println "Deleting data for project: ${id}..."
                restClient.request(GET) {
                    uri.path = "data/projects/${id}/subjects"
                    uri.query = ['format' : 'json']
                }.ResultSet.Result.each { subjectMap ->
                    println "Deleting subject: ${subjectMap.label}..."
                    restClient.request(DELETE) {
                        uri.path = "data/projects/${subjectMap.project}/subjects/${subjectMap.ID}"
                        uri.query = ['removeFiles': 'true']
                    }
                }
            }
        }
    }

    void postData() {
        createUsers()
        createInvestigators()

        projects.each { project ->
            (project.extension as ProjectExtension).createProject()
        }

        projects.each { project ->
            project.subjects.each { subject ->
                (subject.extension as SubjectExtension).createSubject()
            }
        }

        projects.each { project ->
            project.subjects.each { subject ->
                subject.experiments.each { experiment ->
                    (experiment.extension as ExperimentExtension).doCreate()
                }
            }
        }

        projects.each { project ->
            project.secondarySubjects.each { subject ->
                subject.experiments.each { experiment ->
                    (experiment.extension as ExperimentExtension).doCreate()
                }
            }
        }
    }

    void createUsers() {
        Set<String> xnatUsers = Users.queryFromXnat().toSet()

        if (!skipUserCreation) {
            final Set<String> allRequiredUsers = []

            projects.each { project ->
                (project.owners.username + project.members.username + project.collaborators.username).each { user ->
                    allRequiredUsers << user
                }
            }

            final Set<String> usersToCreate = allRequiredUsers - xnatUsers

            //noinspection GroovyAssignabilityCheck
            allRequiredUsers.intersect(xnatUsers).each { user ->
                println "XNAT user '${user}' already exists..."
            }

            usersToCreate.each { user ->
                println "Creating XNAT user ${user}..."
                restClient.request(POST) {
                    uri.path = 'xapi/users'
                    requestContentType = JSON
                    body = Users.constructDefault(user)

                    response.success = {
                        println "Successfully created XNAT user '${user}'."
                    }
                }
            }
        }
        Users.users = Users.queryFromXnat()
    }

    void createInvestigators() {
        final Set<Investigator> currentInvestigators = Investigators.queryAllFromXnat().toSet()
        final Set<Investigator> requiredInvestigators = []

        projects.each { project ->
            final Set<Investigator> projectInvestigators = project.investigators
            final Investigator projectPI = project.pi
            if (projectPI != null) projectInvestigators << projectPI

            requiredInvestigators.addAll(projectInvestigators)
        }

        final Set<Investigator> investigatorsToCreate = requiredInvestigators - currentInvestigators
        investigatorsToCreate.each { investigator ->
            (investigator.extension as InvestigatorExtension).create()
        }
        Investigators.fullListInvestigators = Investigators.queryAllFromXnat()
    }

}