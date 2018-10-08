package org.nrg.populate

import org.apache.commons.net.ftp.*
import org.nrg.populate.enums.ActionRequired
import org.nrg.populate.tcia.TciaSpec
import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_objects.extensions.XPopProjectSetupExtension
import org.nrg.xnat.pogo.Project

class DataManager {
    private final boolean refreshData
    private final boolean refreshYaml
    private final List<String> projects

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
            final FTPClient ftp = connectToFTP()

            requiredData.each { project ->
                final String projectId = project.getId()
                (project.extension as XPopProjectSetupExtension).setDataPath(PathUtils.defaultPathForZip(projectId))
                println("Downloading data for ${projectId}...")
                downloadFile(ftp, "/pub/data/xnat_populate/${projectId}.zip", new File(PathUtils.defaultPathForZip(projectId)))
            }

            closeFTP(ftp)
        }
        if (requireUnzip.size() + requiredData.size() > 0) {
            (requiredData + requireUnzip).each { project ->
                Globals.antBuilder.unzip(src: (project.extension as XPopProjectSetupExtension).getDataPath(), dest: "data")
                (project.extension as XPopProjectSetupExtension).setDataPath(PathUtils.defaultPathForData(project.getId()))
            }
        }
    }

    FTPClient connectToFTP() {
        final FTPClient ftp = new FTPClient()
        ftp.connect('ftp.nrg.wustl.edu')
        ftp.login("anonymous", 'xnatselenium@gmail.com')
        assert FTPReply.isPositiveCompletion(ftp.getReplyCode())
        ftp.enterLocalPassiveMode()
        ftp.setFileTransferMode(FTPClient.BLOCK_TRANSFER_MODE)
        ftp.setFileType(FTPClient.BINARY_FILE_TYPE)
        ftp
    }

    void downloadFile(FTPClient ftpClient, String filePath, File localFile) {
        final OutputStream output = new FileOutputStream(localFile)
        ftpClient.retrieveFile(filePath, output)
        output.close()
        assert ftpClient.getReplyCode() != 550
    }

    void closeFTP(FTPClient ftpClient) {
        ftpClient.logout()
        ftpClient.disconnect()
    }

    void downloadYaml(String projectId) {
        final FTPClient ftpClient = connectToFTP()
        downloadFile(ftpClient, "/pub/data/xnat_populate/${projectId}_metadata.yaml", new File(PathUtils.defaultPathForYaml(projectId)))
        closeFTP(ftpClient)
    }

}
