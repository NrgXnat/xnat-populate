package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.populate.util.Globals
import org.nrg.populate.xnat_objects.extensions.XPopProjectSetupExtension
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession
import org.nrg.xnat.pogo.experiments.SubjectAssessor
import org.nrg.xnat.pogo.extensions.subject_assessor.SessionImportExtension

class DefaultSessionExtension extends SessionImportExtension {

    String src
    Map<String, Map> pipelines = [:]

    DefaultSessionExtension(ImagingSession session) {
        super(Globals.xnatClient, session, null)
    }

    Map getDefaultPipelineParams(Project project, Subject subject) {
        ['project': project.id, 'subject': xnatInterface.getAccessionNumber(subject), 'xnat_id': xnatInterface.getAccessionNumber(parentObject as SubjectAssessor), 'sessionId': parentObject.label]
    }

    @Override
    void create(Project project, Subject subject) {
        setSessionZip(new File(src ?: "${(project.extension as XPopProjectSetupExtension).dataPath}/${parentObject}.zip"))
        try {
            super.create(project, subject)
            println "Imaging session '${parentObject}' successfully created"
        } catch (Exception | Error e) {
            println "WARNING: failed to upload session ${parentObject.label} due to: ${e}"
        }
        Globals.sleep()

        if (!pipelines.isEmpty()) {
            xnatInterface.waitForAutoRun(parentObject.project(project) as ImagingSession, 600)
        }

        pipelines.each { pipeline, params ->
            final Map pipelineParams = getDefaultPipelineParams(project, subject)
            pipelineParams.putAll(params)

            xnatInterface.queryBase().queryParams(pipelineParams).post(xnatInterface.formatRestUrl("/projects/${project}/pipelines/${pipeline}/experiments/${parentObject}")).then().assertThat().statusCode(200)
            println "Successfully launched pipeline ${pipeline} for session '${parentObject}'."
        }
    }

}
