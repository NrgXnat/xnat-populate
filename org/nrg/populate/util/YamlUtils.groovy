package org.nrg.populate.util

import org.nrg.populate.jackson.object_mapping.YamlObjectMapper
import org.nrg.populate.xnat_objects.Pipeline
import org.nrg.populate.xnat_objects.Project

class YamlUtils {
    private static final List<Project> projectList = new ArrayList<>()
    private static final YamlObjectMapper yamlObjectMapper = new YamlObjectMapper()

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
        yamlObjectMapper.readValue(new File(yamlPath), deserializedObjectClass)
    }

    static <X> X deserializeString(String yaml, Class<X> deserializedObjectClass) {
        yamlObjectMapper.readValue(yaml, deserializedObjectClass)
    }

    static <X> List<X> deserializeResources(Map<String, Map> resourceMap, Class<X> resourceClass) {
        SerializationUtils.deserializeMapList(resourceMap, 'folder', resourceClass)
    }

    static void writeToFile(File file, Object object) {
        yamlObjectMapper.writeValue(file, object)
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
