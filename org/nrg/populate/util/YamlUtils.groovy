package org.nrg.populate.util

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import org.nrg.framework.services.YamlObjectMapper
import org.nrg.populate.xnat_objects.Pipeline
import org.nrg.populate.xnat_objects.Project

class YamlUtils {
    private static final ObjectMapper om = new ObjectMapper()
    private static final List<Project> projectList = new ArrayList<>()

    static List<Project> deserializeProjects(List<String> projects) {
        projectList.clear()
        projects.each { project ->
            final String yamlPath = PathUtils.findYaml(project)
            if (yamlPath != null) {
                projectList << deserializeYaml(yamlPath, Project.class)
                println "Parsed YAML for project ${project}."
            }
        }
        Globals.projects = projectList
        return projectList
    }

    static Pipeline deserializePipeline(String pipeline) {
        new Pipeline(pipeline, deserializeYaml("pipelines/${pipeline}.yaml", Map.class))
    }

    static List<Project> getProjects() {
        return projectList
    }

    static <X> X deserializeYaml(String yamlPath, Class<X> deserializedObjectClass) {
        final YamlObjectMapper yamlObjectMapper = new YamlObjectMapper()
        yamlObjectMapper.enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT) // need to do this for empty pipeline "maps"
        yamlObjectMapper.readValue(new File(yamlPath), deserializedObjectClass)
    }

    static <X> X deserializeString(String yaml, Class<X> deserializedObjectClass) {
        final YamlObjectMapper yamlObjectMapper = new YamlObjectMapper()
        yamlObjectMapper.enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT) // need to do this for empty pipeline "maps"
        yamlObjectMapper.readValue(yaml, deserializedObjectClass)
    }

    static <X> List<X> deserializeResources(Map<String, Map> resourceMap, Class<X> resourceClass) {
        SerializationUtils.deserializeMapList(resourceMap, 'folder', resourceClass)
    }

    static String formDataToYaml(String formData) {
        String yaml = ''
        String[] pairs = formData.split('&')
        for (String pair in pairs) {
            String[] splitPair = pair.split('=')
            String parameter = URLDecoder.decode(splitPair[0], 'UTF-8').replace("'", "\\'")
            String value = (splitPair.length > 1) ? URLDecoder.decode(pair.split('=')[1], 'UTF-8').replace("'", "\\'") : ''
            yaml += "'${parameter}' : '${value}'\n"
        }
        yaml
    }

}
