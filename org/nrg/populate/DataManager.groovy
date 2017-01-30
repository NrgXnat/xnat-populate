package org.nrg.populate

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.ObjectNode
import com.fasterxml.jackson.databind.node.TextNode
import org.apache.commons.net.ftp.*
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.YamlUtils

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
                    if (new File(PathUtils.dataPathForYaml(project)).exists()) {
                        new File(PathUtils.dataPathForYaml(project)).delete()
                    }
                }
            }
        }
    }

    void downloadData() {
        List<JsonNode> requiredData = []
        List<JsonNode> requireUnzip = []
        List<String> projectYamlPaths = []
        new File('data').mkdir()

        for (project in projects) {
            String yamlPath = PathUtils.findYaml(project)
            if (yamlPath != null) projectYamlPaths << yamlPath
        }

        YamlUtils.setProjectYamls(projectYamlPaths)
        List<JsonNode> projectMetadata = YamlUtils.getProjectYamls()

        for (JsonNode project in projectMetadata) {
            if (!PathUtils.setDataFolder(project)) {
                println 'Script will search for the project zip.'
                if (PathUtils.setDataZip(project)) {
                    requireUnzip << project
                } else {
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

            for (TextNode projectNode in requiredData.id) {
                String project = projectNode.asText()
                OutputStream output = new FileOutputStream(new File(PathUtils.dataPathForZip(project)))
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
                (ObjectNode)project.put('data_path', PathUtils.dataPathForData(project.id.asText() as String))
            }
        }
    }
}
