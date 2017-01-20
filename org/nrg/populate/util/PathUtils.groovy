package org.nrg.populate.util

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.ObjectNode

class PathUtils {

    static String dataPathForYaml(String project) {
        "data/${project}_metadata.yaml"
    }

    static String dataPathForZip(String project) {
        "data/${project}.zip"
    }

    static String dataPathForData(String project) {
        "data/${project}"
    }

    static String[] possibleYamlPaths(String project) {
        [dataPathForYaml(project), "sample_projects/${project}_metadata.yaml"]
    }

    static String[] possibleDataPaths(String project) {
        [dataPathForData(project), "sample_projects/${project}"]
    }

    static String[] possibleZipPaths(String project) {
        [dataPathForZip(project)]
    }

    static String findYaml(String project) {
        for (String path in possibleYamlPaths(project)) {
            if (new File(path).exists()) {
                println "Metadata YAML for ${project} found in: ${path}"
                return path
            } else {
                println "Metadata YAML for ${project} not found in: ${path}..."
            }
        }
        println "WARNING: Metadata.yaml for ${project} not found."
        return null
    }

    // Returns true iff data folder is found or it is not required (src empty)
    static boolean setDataFolder(JsonNode project) {
        String projectId = project.id.asText()
        ObjectNode projectNode = (ObjectNode)project

        for (String path in possibleDataPaths(projectId)) {
            if (new File(path).exists() && new File(path).isDirectory()) {
                projectNode.put('data_path', path)
                println "Data folder for ${projectId} found in: ${path}"
                return true
            }
        }

        if (project.has('src')) {
            String src = project.src.asText()
            if ('empty'.equals(src)) {
                projectNode.put('data_path', 'empty')
                return true
            } else if (new File(src).exists() && new File(src).isDirectory()) {
                projectNode.put('data_path', src)
                println "Data folder for ${projectId} found in: ${src}"
                return true
            }
        }
        println "Data folder for ${projectId} not found directly."
        return false
    }

    // Returns true iff data zip found
    static boolean setDataZip(JsonNode project) {
        String projectId = project.id.asText()
        ObjectNode projectNode = (ObjectNode)project

        for (String path in possibleZipPaths(projectId)) {
            if (new File(path).exists()) {
                projectNode.put('data_path', path)
                println "Data zip for ${projectId} found in: ${path}"
                return true
            }
        }

        if (project.has('src')) {
            String src = project.src.asText()
            if (new File(src).exists()) {
                projectNode.put('data_path', src)
                println "Data zip for ${projectId} found in: ${src}"
                return true
            } else {
                println "WARNING: project src specified, but project data could not be found at the path: ${src}"
            }
        }

        println "Data zip for ${projectId} not found."
        projectNode.put('data_path', dataPathForZip(projectId))
        return false
    }

}