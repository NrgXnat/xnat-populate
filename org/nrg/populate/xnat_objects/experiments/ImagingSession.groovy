package org.nrg.populate.xnat_objects.experiments

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import groovyx.net.http.Method
import org.nrg.populate.jackson.serializers.SessionSerializer
import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.SerializationUtils
import org.nrg.populate.xnat_objects.Project
import org.nrg.populate.xnat_objects.Subject
import org.nrg.populate.xnat_objects.experiments.SessionAssessor
import org.nrg.populate.xnat_objects.resources.Resource
import org.nrg.populate.xnat_objects.resources.ScanResource

import java.nio.file.Files
import java.nio.file.Path

import static groovyx.net.http.Method.GET

@JsonSerialize(using = SessionSerializer)
class ImagingSession extends SubjectAssessor {

    protected List<Scan> scans = new ArrayList<>()

    ImagingSession(String label) {
        this.label = label
    }

    ImagingSession() {}

    List<Scan> getScans() {
        return scans
    }

    @JsonProperty('scans')
    void unpackScans(Map<String, Map> scanMaps) {
        scans.addAll(SerializationUtils.deserializeMapList(scanMaps, 'id', Scan.class))
    }

    @Override
    void setAdditionalValues(Project project, Subject subject) {
        super.setAdditionalValues(project, subject)
        scans.each { scan ->
            scan.setAdditionalValues(owner)
        }
    }

    @Override
    void create() {
        uploadSession()
        addScans()
        uploadResources()
        createAssessors()
        runPipelines()
        shareSession()
    }

    protected void uploadSession() {
        final String sessionPath = (src == null) ? "${primaryProject.dataPath}/${label}.zip" : src
        Globals.xnatClient.request(Method.POST) {
            final File zip = new File(sessionPath)
            uri.path = '/data/services/import'
            uri.query = ['dest': '/archive', 'PROJECT_ID': primaryProject.id, 'inbody': true]
            send("application/zip", zip)

            response.success = { resp, reader ->
                println "Imaging session '${label}' successfully created"
            }

            response.failure = { resp ->
                println "Failed to create session '${label}' due to ${resp.statusLine}."
            }
        }
    }

    protected void addScans() {
        scans.each { scan ->
            scan.addScan()
        }
    }

    protected void shareSession() {
        shares.each { share ->
            share.shareSession(owner)
        }
    }

    protected void runPipelines() {
        pipelines.each { pipeline, params ->
            final Map pipelineParams = getDefaultPipelineParams()
            pipelineParams.putAll(params)

            Globals.xnatClient.request(Method.POST) {
                uri.path = "/data/projects/${primaryProject.id}/pipelines/${pipeline}/experiments/${label}"
                uri.query = pipelineParams

                response.success = {
                    println "Successfully launched pipeline ${pipeline} for session '${label}'."
                }

                response.failure = { resp ->
                    println "Could not launch pipeline ${pipeline} for session '${label}' due to ${resp.statusLine}."
                }
            }
        }
    }

    protected void createAssessors() {
        assessors.each { assessor ->
            assessor.create()
        }
    }

    Map getDefaultPipelineParams() {
        ['project': primaryProject.id, 'subject' : subject.getID(), 'xnat_id' : getID(), 'sessionId' : label]
    }

    static ImagingSession parseSession(String project, String subject, Map sessionMap) {
        // method identifies session type. does not handles resources
        // logic: no scans -> empty session, all scans are 'simple' (can be uploaded all in 1 zip through session importer) and no session resources -> simple session, other -> imaging session

        final ImagingSession session
        final String sessionLabel = sessionMap.label

        final List<String> scanIds = Globals.xnatClient.request(GET) {
            uri.path = "/data/projects/${project}/subjects/${subject}/experiments/${sessionLabel}/scans"
            uri.query = ['format' : 'json']
        }.ResultSet.Result.collect { it.ID }

        final boolean hasResources = assessorHasResources(project, subject, sessionLabel)

        final List<Map> scanResponses = scanIds.collect { scan ->
            final Map scanMap = Globals.xnatClient.request(GET) {
                uri.path = "/data/projects/${project}/subjects/${subject}/experiments/${sessionLabel}/scans/${scan}"
                uri.query = ['format' : 'json']
            }.items.get(0) as Map
            scanMap['ID'] = scan
            scanMap
        }

        final List<Map> simpleScans, complexScans
        (simpleScans, complexScans) = scanResponses.split { Scan.scanIsSimple(it) }

        final Path sessionFolder = PathUtils.exportDir(project).resolve(sessionLabel)
        final Path sessionZip = PathUtils.exportDir(project).resolve("${sessionLabel}.zip")
        if (!simpleScans.isEmpty()) Files.createDirectory(sessionFolder)

        simpleScans.each { scan ->
            ['DICOM', 'secondary'].each { resource ->
                if (Scan.scanHasResource(scan, resource)) {
                    final Resource dataResource = new ScanResource()
                    dataResource.setProject(project)
                    dataResource.setSubject(subject)
                    dataResource.setExperiment(sessionLabel)
                    dataResource.setScan(scan.ID as String)
                    dataResource.setFolder(resource)
                    final Path zippedResource = dataResource.downloadResource()
                    final Path destination = sessionFolder.resolve("${scan.ID}_${resource}")
                    Files.createDirectory(destination)
                    Globals.antBuilder.unzip(src: zippedResource.toFile(), dest: destination.toFile())
                    Files.delete(zippedResource)
                }
            }
        }

        final List<Scan> complexScanObjects = complexScans.collect { complexScan ->
            final Scan scanObject = SerializationUtils.deserializeObject(complexScan.data_fields, Scan, false)
            scanObject.setXsiType(complexScan.meta.'xsi:type' as String)
            final Resource dummyResource = new ScanResource()
            dummyResource.setProject(project)
            dummyResource.setSubject(subject)
            dummyResource.setExperiment(sessionLabel)
            dummyResource.setScan(scanObject.getId())
            scanObject.addResources(dummyResource.extractResources())
            scanObject
        }

        if (!simpleScans.isEmpty()) {
            Globals.antBuilder.zip(basedir: sessionFolder, destfile: sessionZip)
            sessionFolder.deleteDir()
        }

        if (!hasResources && complexScans.isEmpty()) {
            session = new SimpleSession(sessionLabel)
        } else if (simpleScans.isEmpty()) {
            session = new EmptySession()
            session.scans = complexScanObjects
            session.label = sessionLabel
            session.xsiType = sessionMap.xsiType
        } else {
            session = new ImagingSession(sessionLabel)
            session.scans = complexScanObjects
        }

        session
    }

}
