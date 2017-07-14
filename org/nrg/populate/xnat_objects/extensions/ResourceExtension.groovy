package org.nrg.populate.xnat_objects.extensions

import groovy.io.FileType
import org.apache.commons.io.FileUtils
import org.apache.commons.lang3.RandomStringUtils
import org.apache.commons.lang3.StringUtils
import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.SerializationUtils
import org.nrg.xnat.Extension
import org.nrg.xnat.pojo.resources.Resource
import org.nrg.xnat.pojo.resources.ResourceFile

import java.nio.file.Files
import java.nio.file.Path

import static groovyx.net.http.Method.*

class ResourceExtension implements Extension<Resource> {

    Resource resource
    String path
    String subFolder // allow resources to sit in a folder within the project folder

    ResourceExtension(Resource resource) {
        setResource(resource)
        resource.extension(this)
    }

    private void createResourceFolder() {
        Globals.xnatClient.request(PUT) {
            uri.path = "${resource.resourceUrl()}/resources/${resource.folder}"

            response.success = { resp ->
                println "Resource folder ${resource.folder} created..."
            }

            response.failure = { resp ->
                println "Could not create resource folder ${resource.folder} due to ${resp.statusLine}..."
            }
        }
    }

    void uploadResources() {
        createResourceFolder()
        resource.resourceFiles.each { file ->
            (file.extension as ResourceFileExtension).upload()
        }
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
        resource.resourceFiles.each { file ->
            file.setResourceFolder(resource)
        }
    }

    void copyValuesTo(Resource destination) {
        if (resource.project != null) destination.setProject(resource.project)
        if (resource.subject != null) destination.setSubject(resource.subject)
        if (resource.subjectAssessor != null) destination.setSubjectAssessor(resource.subjectAssessor)
        if (resource.sessionAssessor != null) destination.setSessionAssessor(resource.sessionAssessor)
        if (resource.scan != null) destination.setScan(resource.scan)
    }

    // call on a dummy Resource object at the correct level
    List<Resource> extractResources() {
        final Class<? extends Resource> resourceClass = resource.class
        final List resourceMaps = Globals.xnatClient.request(GET) {
            uri.path = "${resource.resourceUrl()}/resources"
            uri.query = ['format' : 'json']
        }.ResultSet.Result

        final List<Resource> resources = SerializationUtils.deserializeList(resourceMaps, resourceClass, Globals.LOOSE_XNAT_REST_READER)
        resources.each { resource ->
            copyValuesTo(resource)
            (resource.extension as ResourceExtension).extractFileData()
        }
        resources
    }

    Path downloadResource() {
        final Path download = Files.createTempFile('XNAT_temp_file', '.zip')

        Globals.xnatClient.request(GET) {
            uri.path = "${resource.resourceUrl()}/resources/${resource.folder}/files"
            uri.query = ['format' : 'zip']

            response.success = { resp, content ->
                FileUtils.copyInputStreamToFile(content as InputStream, download.toFile())
            }
        }
        download
    }

    protected void extractFileData() {
        final List<Map> fileResponse = Globals.xnatClient.request(GET) {
            uri.path = "${resource.resourceUrl()}/resources/${resource.folder}/files"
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
        final Path resourceDir = PathUtils.exportDir(resource.project.id).resolve(resourceDirName)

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
            final ResourceFile resourceFile = new ResourceFile(resource, name)
            resourceFile.extension(new ResourceFileExtension(resourceFile))
            if (StringUtils.isNotEmpty(content)) resourceFile.setContent(content)
            resource.resourceFiles << resourceFile
        }

        if (!filesInSubdirs.isEmpty()) {
            Globals.antBuilder.zip(basedir: unzippedResources, destfile: resourceDir.resolve('otherfiles.zip'))
            final ResourceFile resourceFile = new ResourceFile(resource, 'otherfiles.zip')
            resourceFile.extension(new ResourceFileExtension(resourceFile))
            resourceFile.setUnzip(true)
            resource.resourceFiles << resourceFile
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
