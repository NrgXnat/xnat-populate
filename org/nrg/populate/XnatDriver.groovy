package org.nrg.populate

import groovyx.net.http.HTTPBuilder
import org.nrg.populate.util.Globals
import org.nrg.populate.xnat_collections.Investigators
import org.nrg.populate.xnat_collections.Users
import org.nrg.populate.xnat_objects.Investigator
import org.nrg.populate.xnat_objects.Project

import static groovyx.net.http.ContentType.*
import static groovyx.net.http.Method.*
import org.apache.http.entity.FileEntity

class XnatDriver {
    private final HTTPBuilder restClient
    private final List<Project> projects
    private final boolean skipUserCreation

    XnatDriver(String username, String password, String url, boolean insecure, boolean skipUserCreation) {
        restClient = new HTTPBuilder(url)
        if (insecure) restClient.ignoreSSLIssues()
        restClient.auth.basic(username, password)
        restClient.encoder.'application/zip' = this.&encodeZipFile
        restClient.parser.'text/uri-list' = restClient.parser.'text/plain'
        Globals.xnatClient = restClient
        this.skipUserCreation = skipUserCreation
        projects = Globals.projects
    }

    void initialize() {
        restClient.request(GET) {
            uri.path = '/xapi/siteConfig/initialized'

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
            uri.path = '/xapi/siteConfig'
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

    void fresh() {
        println "Deleting existing projects..."
        def request = restClient.request(GET, JSON) { req ->
            uri.path = "/data/projects"
        }
        for (String id in request.ResultSet.Result.ID) {
            if (projects.any {it.id == id}) {
                println "Deleting project: ${id}..."
                restClient.request(DELETE) { req ->
                    uri.path = "/data/projects/${id}"
                    uri.query = ['removeFiles': 'true']
                }
            }
        }
    }

    void postData() {
        createUsers()
        createInvestigators()

        projects.each { project ->
            project.createProject()
        }

        projects.each { project ->
            project.subjects.each { subject ->
                subject.createSubject()
            }
        }

        projects.each { project ->
            project.subjects.each { subject ->
                subject.experiments.each { experiment ->
                    experiment.create()
                }
            }
        }

        //experimentManager.createExperiments(projectMetadata)
        //experimentManager.createSecondarySessions(projectMetadata)
        //experimentManager.shareSessions(projectMetadata)
    }

    void createUsers() {
        Set<String> xnatUsers = Users.queryFromXnat().toSet()

        if (!skipUserCreation) {
            final Set<String> allRequiredUsers = []

            projects.each { project ->
                (project.owners + project.members + project.collaborators).each { user ->
                    allRequiredUsers << user
                }
            }

            final Set<String> usersToCreate = allRequiredUsers - xnatUsers.toSet()

            //noinspection GroovyAssignabilityCheck
            allRequiredUsers.intersect(xnatUsers.toSet()).each { user ->
                println "XNAT user '${user}' already exists..."
            }

            usersToCreate.each { user ->
                println "Creating XNAT user ${user}..."
                restClient.request(POST) {
                    uri.path = '/xapi/users'
                    requestContentType = JSON
                    body = ['email': 'xnatselenium@gmail.com', 'username': user, 'password': user, 'enabled': 'true', 'verified': 'true', 'firstName': 'Sample', 'lastName': 'User']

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
            if (projectPI != null) projectInvestigators.add(projectPI)

            requiredInvestigators.addAll(projectInvestigators)
        }

        final Set<Investigator> investigatorsToCreate = requiredInvestigators - currentInvestigators
        investigatorsToCreate.each { investigator ->
            investigator.create()
        }
        Investigators.fullListInvestigators = Investigators.queryAllFromXnat()
    }

    private static FileEntity encodeZipFile(Object data ) throws UnsupportedEncodingException {
        // Taken from http://agileice.blogspot.com/2009/08/groovy-restclient-and-putting-zip-files.html
        if (data instanceof File) {
            def entity = new FileEntity((File) data, "application/zip")
            entity.setContentType("application/zip")
            return entity
        } else {
            throw new IllegalArgumentException("Don't know how to encode ${data.class.name} as a zip file")
        }
    }

}