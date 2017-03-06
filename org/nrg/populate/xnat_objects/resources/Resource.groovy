package org.nrg.populate.xnat_objects.resources

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import groovy.io.FileType
import org.apache.commons.io.FileUtils
import org.apache.commons.lang.RandomStringUtils
import org.apache.commons.lang.StringUtils
import org.nrg.populate.jackson.serializers.ResourceSerializer
import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.SerializationUtils

import java.nio.file.Files
import java.nio.file.Path

import static groovyx.net.http.Method.*

@JsonSerialize(using = ResourceSerializer)
abstract class Resource {
    protected String project, subject, experiment, scan, assessor
    protected String path
    protected String subFolder
    protected String folder
    protected List<ResourceFile> resourceFiles = new ArrayList<>()

    abstract String resourceUrl()

    protected void createResourceFolder() {
        Globals.xnatClient.request(PUT) {
            uri.path = "${resourceUrl()}/resources/${folder}"

            response.success = { resp ->
                println "Resource folder ${folder} created..."
            }

            response.failure = { resp ->
                println "Could not create resource folder ${folder} due to ${resp.statusLine}..."
            }
        }
    }

    void uploadResources() {
        createResourceFolder()
        resourceFiles.each { file ->
            file.upload()
        }
    }

    String getProject() {
        return project
    }

    void setProject(String project) {
        this.project = project
    }

    String getSubject() {
        return subject
    }

    void setSubject(String subject) {
        this.subject = subject
    }

    String getExperiment() {
        return experiment
    }

    void setExperiment(String experiment) {
        this.experiment = experiment
    }

    String getScan() {
        return scan
    }

    void setScan(String scan) {
        this.scan = scan
    }

    String getAssessor() {
        return assessor
    }

    void setAssessor(String assessor) {
        this.assessor = assessor
    }

    String getPath() {
        return path
    }

    void setPath(String path) {
        this.path = path
    }

    String getSubFolder() {
        return subFolder
    }

    void setSubFolder(String subFolder) {
        this.subFolder = subFolder
    }

    String getFolder() {
        return folder
    }

    void setFolder(String folder) {
        this.folder = folder
    }

    @JsonProperty
    void setLabel(String label) {
        setFolder(label)
    }

    List<ResourceFile> getResourceFiles() {
        return resourceFiles
    }

    @JsonProperty('files')
    void setResourceFiles(String[] files) {
        files.each { file ->
            resourceFiles << new ResourceFile(file)
        }
    }

    @JsonProperty('complexFiles')
    void extractComplexFiles(Map<String, Map> fileMaps) {
        resourceFiles.addAll(SerializationUtils.deserializeMapList(fileMaps, 'name', ResourceFile.class))
    }

    String getEffectivePath() {
        if (StringUtils.isEmpty(subFolder)) {
            return path
        } else {
            return "${path}/${subFolder}"
        }
    }

    void setAdditionalValues(String path) {
        setPath(path)
        resourceFiles.each { file ->
            file.setResourceFolder(this)
        }
    }

    void copyValuesTo(Resource resource) {
        if (project != null) resource.setProject(project)
        if (subject != null) resource.setSubject(subject)
        if (experiment != null) resource.setExperiment(experiment)
        if (assessor != null) resource.setAssessor(assessor)
        if (scan != null) resource.setScan(scan)
    }

    // call on a dummy Resource object at the correct level
    List<Resource> extractResources() {
        final Class<? extends Resource> resourceClass = this.class
        final List resourceMaps = Globals.xnatClient.request(GET) {
            uri.path = "${resourceUrl()}/resources"
            uri.query = ['format' : 'json']
        }.ResultSet.Result

        final List<Resource> resources = SerializationUtils.deserializeList(resourceMaps, resourceClass, false)
        resources.each { resource ->
            copyValuesTo(resource)
            resource.extractFileData()
        }
        resources
    }

    Path downloadResource() {
        final Path download = Files.createTempFile('XNAT_temp_file', '.zip')

        Globals.xnatClient.request(GET) {
            uri.path = "${resourceUrl()}/resources/${folder}/files"
            uri.query = ['format' : 'zip']

            response.success = { resp, content ->
                FileUtils.copyInputStreamToFile(content as InputStream, download.toFile())
            }
        }
        download
    }

    protected void extractFileData() {
        final List<Map> fileResponse = Globals.xnatClient.request(GET) {
            uri.path = "${resourceUrl()}/resources/${folder}/files"
            uri.query = ['format' : 'json']
        }.ResultSet.Result

        fileResponse.each { file ->
            file['path'] = file.URI.drop(file.URI.indexOf('files/') + 6) // set path equal to what's after /files/ in the URI
        }

        final List<Map<String, String>> filesInSubdirs, filesNotInSubdirs
        (filesInSubdirs, filesNotInSubdirs) = fileResponse.split { file ->
            file.path.contains('/')
        }

        final Path tempDir = Files.createTempDirectory('XP')
        final Path resourceZip = downloadResource()
        final String resourceDirName = "resource_${RandomStringUtils.randomAlphanumeric(10)}"
        final Path resourceDir = PathUtils.exportDir(project).resolve(resourceDirName)

        setSubFolder(resourceDirName)
        Files.createDirectory(resourceDir)
        Globals.antBuilder.unzip(src: resourceZip.toFile(), dest: tempDir)
        Files.delete(resourceZip)
        final Path unzippedResources = findResourceContents(tempDir).toPath()

        filesNotInSubdirs.each { fileRepresentation ->
            final String name = fileRepresentation.path
            final String content = fileRepresentation.file_content

            Files.copy(unzippedResources.resolve(name), resourceDir.resolve(name))
            Files.delete(unzippedResources.resolve(name))
            final ResourceFile resourceFile = new ResourceFile(name)
            if (StringUtils.isNotEmpty(content)) resourceFile.setContent(content)
            resourceFiles << resourceFile
        }

        if (!filesInSubdirs.isEmpty()) {
            Globals.antBuilder.zip(basedir: unzippedResources, destfile: resourceDir.resolve('otherfiles.zip'))
            final ResourceFile resourceFile = new ResourceFile('otherfiles.zip')
            resourceFile.setUnzip(true)
            resourceFiles << resourceFile
        }

        tempDir.deleteDir()
    }

    public findResourceContents = { Path unzippedResources ->
        File current = unzippedResources.toFile()
        File filesDir = null
        while (true) {
            boolean hasSubdir = false
            current.eachFile(FileType.DIRECTORIES) { file ->
                if (file.name == 'files') {
                    filesDir = file
                }
                current = file
                hasSubdir = true
            }
            if (filesDir != null) return filesDir
            if (!hasSubdir) throw new RuntimeException('Could not find files subdirectory')
        }
    }
}