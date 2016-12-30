package org.nrg.populate

import com.fasterxml.jackson.databind.JsonNode
import org.apache.commons.net.ftp.*

import java.nio.file.Files

class DataManager {
    private final boolean refreshData
    private final boolean refreshYaml
    private final String[] projects

    DataManager(boolean refreshData, boolean refreshYaml, File projectList) {
        this.refreshData = refreshData
        this.refreshYaml = refreshYaml
        projects = projectList.readLines()
    }

    void clean() {
        if (refreshData) {
            new File('data').deleteDir()
        }
        if (new File('data').exists()) {
            if (refreshYaml) {
                new File('data').eachFile { file ->
                    if (file.getName().endsWith("yaml")) file.delete()
                }
            }
        }
    }

    void downloadData() {
        def requiredData = []
        def requireUnzip = []
        def requiredYaml = []
        new File('data').mkdir()
        for (project in projects) {
            if (new File("data/${project}").exists()) {
                println "Data for ${project} has already been downloaded. No need to download it again..."
            } else if (new File("data/${project}.zip").exists()) {
                println "Data zip for ${project} has already been downloaded. No need to download it again..."
                requireUnzip << project
            } else {
                requiredData << project
            }

            String dataPath = "data/${project}_metadata.yaml"
            String samplePath = "sample_projects/${project}_metadata.yaml"
            if (new File(dataPath).exists()) {
                println "Metadata.yaml for ${project} has already been downloaded. No need to download it again..."
            } else if (new File(samplePath).exists()){
                println "Metadata.yaml for ${project} found in sample_projects. Copying it over to data for use..."
                Files.copy(new File(samplePath).toPath(), new File(dataPath).toPath())
            } else {
                requiredYaml << project
            }
        }
        if (requiredData.size() + requiredYaml.size() > 0) {
            FTPClient ftp = new FTPClient()
            ftp.connect("ftp.nrg.wustl.edu")
            ftp.login("anonymous", 'xnatselenium@gmail.com')
            assert FTPReply.isPositiveCompletion(ftp.getReplyCode())
            ftp.enterLocalPassiveMode()
            ftp.setFileTransferMode(FTPClient.BLOCK_TRANSFER_MODE)
            ftp.setFileType(FTPClient.BINARY_FILE_TYPE)

            for (project in requiredYaml) {
                OutputStream output = new FileOutputStream(new File("data/${project}_metadata.yaml"))
                println "Downloading metadata.yaml for ${project}..."
                ftp.retrieveFile("/pub/data/xnat_populate/${project}_metadata.yaml", output)
                output.close()
                assert ftp.getReplyCode() != 550
            }

            for (project in requiredData) {
                JsonNode projectMetadata = YamlUtils.getYaml("data/${project}_metadata.yaml");
                if (projectMetadata.has('src')) {
                    if (projectMetadata.src != 'empty') {
                        new AntBuilder().unzip(src: projectMetadata.src, dest: "data")
                    }
                } else {
                    OutputStream output = new FileOutputStream(new File("data/${project}.zip"))
                    println "Downloading data for ${project}..."
                    ftp.retrieveFile("/pub/data/xnat_populate/${project}.zip", output)
                    output.close()
                    assert ftp.getReplyCode() != 550
                }
            }
            ftp.logout()
            ftp.disconnect()
        }
        if (requireUnzip.size() + requiredData.size() > 0) {
            for (String project in requiredData + requireUnzip) {
                new AntBuilder().unzip(src: "data/${project}.zip", dest: "data")
            }
        }
    }
}
