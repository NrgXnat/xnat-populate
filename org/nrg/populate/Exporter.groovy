package org.nrg.populate

import groovyx.net.http.HTTPBuilder
import org.nrg.populate.enums.ExecutionMode
import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_objects.extensions.ProjectExtension
import org.nrg.xnat.pojo.Project

import java.nio.file.Files
import java.nio.file.Paths

class Exporter {

    private HTTPBuilder restClient
    private List<String> projectList
    private List<Project> projects = []

    Exporter(String username, String password, String url, boolean insecure, String projectListFile, boolean preemptive) {
        Globals.mode = ExecutionMode.EXPORT
        restClient = RestManager.buildClient(username, password, url, insecure, preemptive)
        Globals.xnatClient = restClient
        final File projectFile = new File(projectListFile)
        if (projectFile.exists()) {
            println "Data file found: ${projectListFile}..."
            projectList = projectFile.readLines()
            projectList.remove(null)
            projectList.remove('')
            projectList.remove(' ')
        } else {
            println "Data file not found. Interpretting data input as exporting single project: ${projectListFile}..."
            projectList = [projectListFile]
        }
    }

    void export() {
        prepDirectories()
        buildFullProjects()
        writeProjectsToYaml()
    }

    void prepDirectories() {
        Paths.get('export').deleteDir()
        Files.createDirectory(Paths.get('export'))
        projectList.each { id ->
            Files.createDirectory(PathUtils.exportDir(id))
        }
    }

    void buildFullProjects() {
        projectList.each { id ->
            final Project project = ProjectExtension.extractProject(id)
            projects << project
            (project.extension as ProjectExtension).setAdditionalValues()
            println "Project ${id} processed from XNAT..."
        }
    }

    void writeProjectsToYaml() {
        projects.each { project ->
            YamlUtils.writeToFile(new File("export/${project.id}_metadata.yaml"), project)
        }
    }

}
