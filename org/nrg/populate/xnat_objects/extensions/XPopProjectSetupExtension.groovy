package org.nrg.populate.xnat_objects.extensions

import org.nrg.populate.util.Globals
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_collections.Pipelines
import org.nrg.populate.xnat_objects.Pipeline
import org.nrg.xnat.pogo.AnonScript
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.extensions.project.ProjectQueryPutExtension
import org.nrg.xnat.util.ListUtils

class XPopProjectSetupExtension extends ProjectQueryPutExtension {

    String src
    String dataPath
    AnonScript anonScript
    // TODO: secondarySubjects

    private Map<String, Map<String, String>> pipelineMaps = [:]
    private final List<Pipeline> pipelines = []
    private final List<String> pluginDependencies = []

    XPopProjectSetupExtension(Project project) {
        super(Globals.xnatClient, project)
    }

    Map<String, Map<String, String>> getPipelineMaps() {
        return pipelineMaps
    }

    void setPipelineMaps(Map<String, Map<String, String>> pipelineMaps) {
        if (pipelineMaps != null) this.pipelineMaps = pipelineMaps
    }

    List<Pipeline> getPipelines() {
        return pipelines
    }

    void setPipelines(List<Pipeline> pipelines) {
        ListUtils.copyInto(pipelines, this.pipelines)
    }

    List<String> getPluginDependencies() {
        return pluginDependencies
    }

    void setPluginDependencies(List<String> pluginDependencies) {
        ListUtils.copyInto(pluginDependencies, this.pluginDependencies)
    }

    boolean hasPluginDependencies() {
        !pluginDependencies.isEmpty()
    }

    void readPipelines() {
        pipelineMaps.each { key, value ->
            final Pipeline pipeline = (Pipelines.has(key)) ? Pipelines.getPipeline(key) : YamlUtils.deserializePipeline(key)
            if (value != null) pipeline.putAll(value)
            pipeline.put('project', parentObject.id)
            pipelines << pipeline
        }
    }

    @Override
    void create() {
        super.create()
        if (anonScript != null) {
            Globals.xnatClient.setProjectAnonScript(parentObject, anonScript)
            Globals.xnatClient.enableProjectAnonScript(parentObject)
        }
        readPipelines()
        pipelines.each { pipeline ->
            pipeline.addToProject()
        }
    }

    // extraction (from XNAT) methods:

    /*void setAdditionalValues() {
        if (project.projectResources != null) {
            project.projectResources.each { resource ->
                resource.setProject(project)
                (resource.extension as ResourceExtension).setAdditionalValues(dataPath)
            }
        }
        if (project.subjects != null) {
            project.subjects.each { subject ->
                (subject.extension as SubjectExtension).setAdditionalValues(project)
            }
        }
        if (project.secondarySubjects != null) {
            project.secondarySubjects.each { subject ->
                (subject.extension as SubjectExtension).setAdditionalValues(project)
            }
        }
    }

    static Project extractProject(String projectId) {
        final Project project = extractProjectFields(projectId)
        final XPopProjectSetupExtension extension = project.extension as XPopProjectSetupExtension
        extension.extractAccessibility()
        extension.extractUsers()
        extension.extractResources()
        extension.extractSubjects()
        // TODO: anonScript?
        project
    }



    private void extractResources() {
        final Resource dummyResource = new ProjectResource()
        final ResourceExtension dummyExtension = new ResourceExtension(dummyResource)
        dummyResource.setProject(project)
        project.projectResources.addAll((dummyResource.extension as ResourceExtension).extractResources())
    }

    private void extractSubjects() {
        List subjectList = Globals.xnatClient.request(GET) {
            uri.path = "data/projects/${project}/subjects"
            uri.query = ['format' : 'json', 'columns' : 'label,project,gender,handedness,education,race,ethnicity,group,yob,dob,age,height,weight,src']
        }.ResultSet.Result

        subjectList = subjectList.findAll { it.project == project.id }
        subjectList.each { subject ->
            (subject as Map).remove('project')
        }

        project.subjects(SerializationUtils.deserializeList(subjectList, Subject, Globals.LOOSE_XNAT_REST_READER))
        setAdditionalValues()
        project.subjects.each { subject ->
            final Resource dummyResource = new SubjectResource(project, subject, 'dummy')
            final ResourceExtension dummyExtension = new ResourceExtension(dummyResource)
            subject.setResources((dummyResource.extension as ResourceExtension).extractResources())
            (subject.extension as SubjectExtension).extractExperiments()
        }
        // TODO: shares
    }*/

}
