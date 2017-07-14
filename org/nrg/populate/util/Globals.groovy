package org.nrg.populate.util

import com.fasterxml.jackson.databind.ObjectMapper
import groovyx.net.http.HTTPBuilder
import groovyx.net.http.Method
import org.nrg.populate.enums.ExecutionMode
import org.nrg.populate.jackson.object_mapping.YamlReader
import org.nrg.populate.jackson.object_mapping.YamlWriter
import org.nrg.xnat.jackson.mappers.XnatRestReadObjectMapper
import org.nrg.xnat.jackson.mappers.XnatRestWriteObjectMapper
import org.nrg.xnat.pojo.Project

class Globals {

    public static final String CSRF = 'enableCsrfToken'
    public static String siteUrl
    public static HTTPBuilder xnatClient
    public static List<Project> projects
    public static ExecutionMode mode = ExecutionMode.CREATE
    public static final AntBuilder antBuilder = new AntBuilder()
    public static int delay
    public static String csrfRestore
    public static final ObjectMapper STRICT_XNAT_REST_READER = new XnatRestReadObjectMapper(true)
    public static final ObjectMapper LOOSE_XNAT_REST_READER = new XnatRestReadObjectMapper(true)
    public static final ObjectMapper XNAT_REST_WRITER = new XnatRestWriteObjectMapper()
    public static final ObjectMapper XPOP_YAML_READER = new YamlReader()
    public static final ObjectMapper XPOP_YAML_WRITER = new YamlWriter()

    static void sleep() {
        if (delay > 0) {
            sleep(delay)
            println "${delay} millisecond delay..."
        }
    }

    static void invalidateCachedSession() {
        final String currentJsession = xnatClient.request(Method.GET) {
            uri.path = 'data/JSESSION'
        }.text

        xnatClient.request(Method.DELETE) {
            uri.path = "data/JSESSION/${currentJsession}"
        }
    }

}
