package org.nrg.populate

import groovyx.net.http.HTTPBuilder
import org.nrg.populate.enums.ExecutionMode
import org.nrg.populate.util.Globals
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_objects.Project

import java.nio.file.Files
import java.nio.file.Paths

class Exporter {

    private HTTPBuilder restClient
    private List<String> projectList
    private List<Project> projects = []

    Exporter(String username, String password, String url, boolean insecure, String projectListFile) {
        Globals.mode = ExecutionMode.EXPORT
        restClient = RestManager.buildClient(username, password, url, insecure)
        Globals.xnatClient = restClient
        projectList = new File(projectListFile).readLines()
        projectList.remove(null)
        projectList.remove('')
        projectList.remove(' ')
    }

    void export() {
        buildFullProjects()
        writeProjectsToYaml()
    }

    void buildFullProjects() {
        projectList.each { id ->
            final Project project = Project.extractProject(id)
            project.extractSubjects()
            projects << project
        }
    }

    void writeProjectsToYaml() {
        Paths.get('export').deleteDir()
        Files.createDirectory(Paths.get('export'))
        projects.each { project ->
            YamlUtils.writeToFile(new File("export/${project.id}_metadata.yaml"), project)
        }
    }

}
