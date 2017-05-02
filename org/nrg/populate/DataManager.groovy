package org.nrg.populate

import org.apache.commons.net.ftp.*
import org.nrg.populate.enums.ActionRequired
import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_objects.extensions.ProjectExtension
import org.nrg.xnat.pojo.Project

class DataManager {
    private final boolean refreshData
    private final boolean refreshYaml
    private final List<String> projects

    DataManager(boolean refreshData, boolean refreshYaml, String projectList) {
        this.refreshData = refreshData
        this.refreshYaml = refreshYaml
        final File projectListFile = new File(projectList)
        if (projectListFile.exists()) {
            println "Data file found: ${projectListFile}..."
            projects = projectListFile.readLines()
            projects.remove(null)
            projects.remove('')
            projects.remove(' ')
        } else {
            println "Data file not found. Interpretting data input as uploading single project: ${projectList}..."
            projects = [projectList]
        }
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

        List<Project> projectList = YamlUtils.deserializeProjects(projects)
        projectList.each { project ->
            switch (PathUtils.locateData(project)) {
                case ActionRequired.DOWNLOAD:
                    requiredData << project
                    break
                case ActionRequired.UNZIP:
                    requireUnzip << project
                    break
                default:
                    break
            }
        }

        if (requiredData.size() > 0) {
            FTPClient ftp = new FTPClient()
            ftp.connect("ftp.nrg.wustl.edu")
            ftp.login("anonymous", 'xnatselenium@gmail.com')
            assert FTPReply.isPositiveCompletion(ftp.getReplyCode())
            ftp.enterLocalPassiveMode()
            ftp.setFileTransferMode(FTPClient.BLOCK_TRANSFER_MODE)
            ftp.setFileType(FTPClient.BINARY_FILE_TYPE)

            requiredData.each { project ->
                final String projectId = project.getId()
                final OutputStream output = new FileOutputStream(new File(PathUtils.defaultPathForZip(projectId)))
                (project.extension as ProjectExtension).setDataPath(PathUtils.defaultPathForZip(projectId))
                println "Downloading data for ${projectId}..."
                ftp.retrieveFile("/pub/data/xnat_populate/${projectId}.zip", output)
                output.close()
                assert ftp.getReplyCode() != 550
            }

            ftp.logout()
            ftp.disconnect()
        }
        if (requireUnzip.size() + requiredData.size() > 0) {
            (requiredData + requireUnzip).each { project ->
                Globals.antBuilder.unzip(src: (project.extension as ProjectExtension).getDataPath(), dest: "data")
                (project.extension as ProjectExtension).setDataPath(PathUtils.defaultPathForData(project.getId()))
            }
        }

        projectList.each { project ->
            (project.extension as ProjectExtension).setAdditionalValues()
        }
    }
}
