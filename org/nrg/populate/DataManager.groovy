package org.nrg.populate

import org.nrg.populate.enums.ActionRequired
import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_objects.extensions.XPopProjectSetupExtension
import org.nrg.testing.XnatDownloadServerClient
import org.nrg.xnat.pogo.Project

class DataManager {
    private final boolean refreshData
    private final boolean refreshYaml
    private final List<String> projects
    private final XnatDownloadServerClient downloadClient = new XnatDownloadServerClient()

    DataManager(boolean refreshData, boolean refreshYaml, List<String> projectList) {
        this.refreshData = refreshData
        this.refreshYaml = refreshYaml
        projects = projectList
    }

    void clean() {
        if (refreshData) {
            new File('data').deleteDir()
        }
        if (refreshYaml) {
            if (new File('data').exists()) {
                for (String project in projects) {
                    if (new File(PathUtils.defaultPathForYaml(project)).exists()) {
                        new File(PathUtils.defaultPathForYaml(project)).delete()
                    }
                }
            }
        }
    }

    void downloadData() {
        final List<Project> requiredData = []
        final List<Project> requireUnzip = []
        new File('data').mkdir()

        List<Project> projectList = YamlUtils.deserializeProjects(projects, this)
        projectList.each { project ->
            switch (PathUtils.locateData(project)) {
                case ActionRequired.DOWNLOAD :
                    requiredData << project
                    break
                case ActionRequired.UNZIP :
                    requireUnzip << project
                    break
                default :
                    break
            }
        }

        if (requiredData.size() > 0) {
            requiredData.each { project ->
                final String projectId = project.id
                (project.extension as XPopProjectSetupExtension).setDataPath(PathUtils.defaultPathForZip(projectId))
                println("Downloading data for ${projectId}...")
                downloadClient.downloadToFile("xnat_populate/${projectId}.zip", new File(PathUtils.defaultPathForZip(projectId)))
            }
        }
        if (requireUnzip.size() + requiredData.size() > 0) {
            (requiredData + requireUnzip).each { project ->
                Globals.antBuilder.unzip(src: (project.extension as XPopProjectSetupExtension).dataPath, dest: 'data')
                (project.extension as XPopProjectSetupExtension).setDataPath(PathUtils.defaultPathForData(project.id))
            }
        }
    }

    void downloadYaml(String projectId) {
        downloadClient.downloadToFile("xnat_populate/${projectId}_metadata.yaml", new File(PathUtils.defaultPathForYaml(projectId)))
    }

}
