package org.nrg.populate

class PathUtils {

    static String defaultYamlPath(String project) {
        "data/${project}_metadata.yaml"
    }

    static String defaultDataPath(String project) {
        "data/${project}"
    }

    static String defaultDataZip(String project) {
        "data/${project}.zip"
    }

}