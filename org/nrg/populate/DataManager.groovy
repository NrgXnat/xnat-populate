package org.nrg.populate

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.ObjectNode
import org.apache.commons.net.ftp.*

import java.nio.file.Files

class DataManager {
    private final boolean refreshData
    private final boolean refreshYaml
    private final List<String> projects

    DataManager(boolean refreshData, boolean refreshYaml, File projectList) {
        this.refreshData = refreshData
        this.refreshYaml = refreshYaml
        projects = projectList.readLines()
        projects.remove(null)
        projects.remove('')
        projects.remove(' ')
    }

    void clean() {
        if (refreshData) {
            new File('data').deleteDir()
        }
        if (new File('data').exists()) {
            if (refreshYaml) {
                for (String project in projects) {
                    if (new File(PathUtils.defaultYamlPath(project)).exists()) {
                        new File(PathUtils.defaultYamlPath(project)).delete()
                    }
                }
            }
        }
    }

    void downloadData() {
        List<JsonNode> requiredData = []
        List<JsonNode> requireUnzip = []
        new File('data').mkdir()

        for (project in projects) {
            String samplePath = "sample_projects/${project}_metadata.yaml"
            String defaultPath = PathUtils.defaultYamlPath(project)

            if (new File(defaultPath).exists()) {
                println "Metadata.yaml for ${project} has been found in default location: ${defaultPath}..."
            } else if (new File(samplePath).exists()) {
                println "Metadata.yaml for ${project} found in sample_projects. Copying it over to data for use..."
                Files.copy(new File(samplePath).toPath(), new File(defaultPath).toPath())
            } else {
                println "WARNING: Metadata.yaml for ${project} not found."
            }
        }

        YamlUtils.setProjectYamls(projects)
        List<JsonNode> projectMetadata = YamlUtils.getProjectYamls()

        for (JsonNode project in projectMetadata) {
            String projectId = project.id.asText()
            if (YamlUtils.findDataFolder(project)) {
                if (!'empty'.equals(project.data_path.asText())) println "Data folder for ${projectId} found in: ${project.data_path.asText()}..."
            } else {
                println "Data folder for ${projectId} not found directly. Script will search for the project zip."
                if (YamlUtils.findDataZip(project)) {
                    println "Data zip for ${projectId} found in ${project.data_path.asText()}..."
                    requireUnzip << project
                } else {
                    println "Data zip for ${projectId} not found."
                    requiredData << project
                }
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

            for (String project in requiredData.id) {
                OutputStream output = new FileOutputStream(new File(PathUtils.defaultDataZip(project)))
                println "Downloading data for ${project}..."
                ftp.retrieveFile("/pub/data/xnat_populate/${project}.zip", output)
                output.close()
                assert ftp.getReplyCode() != 550
            }
            ftp.logout()
            ftp.disconnect()
        }
        if (requireUnzip.size() + requiredData.size() > 0) {
            for (JsonNode project in requiredData + requireUnzip) {
                new AntBuilder().unzip(src: project.data_path.asText(), dest: "data")
                (ObjectNode)project.put('data_path', PathUtils.defaultDataPath(project.id.asText() as String))
            }
        }
    }
}
