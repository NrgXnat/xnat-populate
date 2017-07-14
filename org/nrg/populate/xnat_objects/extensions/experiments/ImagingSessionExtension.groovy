package org.nrg.populate.xnat_objects.extensions.experiments

import groovyx.net.http.Method
import org.nrg.populate.util.Globals
import org.nrg.populate.util.PathUtils
import org.nrg.populate.util.SerializationUtils
import org.nrg.populate.xnat_objects.experiments.EmptySession
import org.nrg.populate.xnat_objects.experiments.SimpleSession
import org.nrg.populate.xnat_objects.extensions.ProjectExtension
import org.nrg.populate.xnat_objects.extensions.ResourceExtension
import org.nrg.populate.xnat_objects.extensions.ShareExtension
import org.nrg.populate.xnat_objects.extensions.SubjectExtension
import org.nrg.xnat.pojo.DataType
import org.nrg.xnat.pojo.Project
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.experiments.ImagingSession
import org.nrg.xnat.pojo.experiments.Scan
import org.nrg.xnat.pojo.resources.Resource
import org.nrg.xnat.pojo.resources.ScanResource

import java.nio.file.Files
import java.nio.file.Path

import static groovyx.net.http.Method.GET

class ImagingSessionExtension extends SubjectAssessorExtension<ImagingSession> {

    String src
    Map<String, Map> pipelines
    ImagingSession session

    ImagingSessionExtension(ImagingSession session) {
        super(session)
        this.session = session as ImagingSession
    }

    @Override
    void setAdditionalValues(Project project, Subject subject) {
        super.setAdditionalValues(project, subject)

        session.scans.each { scan ->
            (scan.extension as ScanExtension).setAdditionalValues(session)
        }

        session.assessors.each { assessor ->
            (assessor.extension as SessionAssessorExtension).setAdditionalValues(project, subject, session)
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
        final String sessionPath = (src == null) ? "${(experiment.primaryProject.extension as ProjectExtension).dataPath}/${experiment}.zip" : src
        Globals.xnatClient.request(Method.POST) {
            final File zip = new File(sessionPath)
            uri.path = 'data/services/import'
            uri.query = ['dest': '/archive', 'PROJECT_ID': experiment.primaryProject.id, 'inbody': true]
            send("application/zip", zip)

            response.success = { resp, reader ->
                println "Imaging session '${experiment}' successfully created"
            }

            response.failure = { resp ->
                println "Failed to create session '${experiment}' due to ${resp.statusLine}."
            }
        }
        waitForAutoRun()
    }

    protected void addScans() {
        session.scans.each { scan ->
            (scan.extension as ScanExtension).addScan()
        }
    }

    protected void shareSession() {
        experiment.shares.each { share ->
            (share.extension as ShareExtension).shareSession(session)
        }
    }

    protected void runPipelines() {
        pipelines.each { pipeline, params ->
            final Map pipelineParams = getDefaultPipelineParams()
            pipelineParams.putAll(params)

            Globals.xnatClient.request(Method.POST) {
                uri.path = "data/projects/${experiment.primaryProject}/pipelines/${pipeline}/experiments/${experiment}"
                uri.query = pipelineParams

                response.success = {
                    println "Successfully launched pipeline ${pipeline} for session '${experiment}'."
                }

                response.failure = { resp ->
                    println "Could not launch pipeline ${pipeline} for session '${experiment}' due to ${resp.statusLine}."
                }
            }
        }
    }

    protected void createAssessors() {
        session.assessors.each { assessor ->
            (assessor.extension as SessionAssessorExtension).doCreate()
        }
    }

    private void waitForAutoRun() {
        if (session.resources.size() + session.scans.size() + session.assessors.size() > 0) {
            final String sessionID = getID()

            for (int i = 0; i < 10; i++) {
                sleep(3000)
                if (Globals.xnatClient.request(GET) {
                    uri.path = 'data/services/workflows/AutoRun'
                    uri.query = ['experiment' : sessionID, 'format' : 'json']
                }.items.get(0).data_fields.status == 'Complete') break
            }
        }
    }

    Map getDefaultPipelineParams() {
        ['project': experiment.primaryProject.id, 'subject': (experiment.subject.extension as SubjectExtension).getID(), 'xnat_id': getID(), 'sessionId': experiment.label]
    }

    static ImagingSession parseSession(Project project, Subject subject, Map sessionMap) {
        // method identifies session type.
        // logic:
        //   * no simple scans -> empty session,
        //   * all scans are 'simple' (can be uploaded all in 1 zip through session importer) and no session resources, and no session assessors -> simple session,
        //   * other -> imaging session

        final ImagingSession session
        final ImagingSessionExtension sessionExtension
        final String sessionLabel = sessionMap.label

        final List<String> scanIds = Globals.xnatClient.request(GET) {
            uri.path = "data/projects/${project}/subjects/${subject}/experiments/${sessionLabel}/scans"
            uri.query = ['format' : 'json']
        }.ResultSet.Result.collect { it.ID }

        final boolean hasResources = assessorHasResources(project.id, subject.label, sessionLabel)

        final List<Map> scanResponses = scanIds.collect { scan ->
            final Map scanMap = Globals.xnatClient.request(GET) {
                uri.path = "data/projects/${project}/subjects/${subject}/experiments/${sessionLabel}/scans/${scan}"
                uri.query = ['format' : 'json']
            }.items.get(0) as Map
            scanMap
        }

        final List<Map> simpleScans, complexScans
        (simpleScans, complexScans) = scanResponses.split { ScanExtension.scanIsSimple(it) }

        final Path sessionFolder = PathUtils.exportDir(project.id).resolve(sessionLabel) // for simple scans
        final Path sessionZip = PathUtils.exportDir(project.id).resolve("${sessionLabel}.zip") // zipped simple scans
        if (!simpleScans.isEmpty()) Files.createDirectory(sessionFolder)

        if (simpleScans.isEmpty()) {
            session = new EmptySession()
            session.extension(new EmptySessionExtension(session))
        } else if (!hasResources && complexScans.isEmpty() && !hasSessionAssessors(project.id, subject.label, sessionLabel)) {
            session = new SimpleSession(sessionLabel)
            session.extension(new SimpleSessionExtension(session))
        } else {
            session = new ImagingSession()
            session.extension(new ImagingSessionExtension(session))
        }
        session.label(sessionLabel)

        simpleScans.each { scan ->
            ['DICOM', 'secondary'].each { resource ->
                if (ScanExtension.scanHasResource(scan, resource)) {
                    final Resource dataResource = new ScanResource()
                    final ResourceExtension resourceExtension = new ResourceExtension(dataResource)
                    dataResource.project(project).subject(subject).subjectAssessor(session).scan(new Scan().id(scan.data_fields.ID as String)).folder(resource)

                    final Path zippedResource = (resourceExtension as ResourceExtension).downloadResource()
                    final Path destination = sessionFolder.resolve("${scan.data_fields.ID}_${resource}")
                    Files.createDirectory(destination)
                    Globals.antBuilder.unzip(src: zippedResource.toFile(), dest: destination.toFile())
                    Files.delete(zippedResource)
                }
            }
        }

        final List<Scan> complexScanObjects = complexScans.collect { complexScan ->
            final Scan scanObject = SerializationUtils.deserializeObject(complexScan.data_fields, Scan, Globals.LOOSE_XNAT_REST_READER)
            scanObject.setXsiType(complexScan.meta.'xsi:type' as String)
            final Resource dummyResource = new ScanResource()
            final ResourceExtension resourceExtension = new ResourceExtension(dummyResource)
            dummyResource.project(project).subject(subject).subjectAssessor(session).scan(scanObject)

            scanObject.setScanResources(resourceExtension.extractResources())
            scanObject
        }

        if (!simpleScans.isEmpty()) {
            Globals.antBuilder.zip(basedir: sessionFolder, destfile: sessionZip)
            sessionFolder.deleteDir()
        }

        session.setScans(complexScanObjects)
        session.setDataType(new DataType().xsiType(sessionMap['xsiType'] as String))

        session
    }

    void extractAssessors() {
        List assessorMaps = Globals.xnatClient.request(GET) {
            uri.path = "data/projects/${experiment.primaryProject}/subjects/${experiment.subject}/experiments/${experiment}/assessors"
            uri.query = ['format' : 'json']
        }.ResultSet.Result

        assessorMaps.each { assessor ->
            final String assessorLabel = assessor['label']
            session.assessors << SessionAssessorExtension.extractSessionAssessor(experiment.primaryProject, experiment.subject, experiment as ImagingSession, assessorLabel)
        }
    }

    static boolean hasSessionAssessors(String project, String subject, String session) {
        List assessorMaps = Globals.xnatClient.request(GET) {
            uri.path = "data/projects/${project}/subjects/${subject}/experiments/${session}/assessors"
            uri.query = ['format' : 'json']
        }.ResultSet.Result
        !assessorMaps.isEmpty()
    }

}
