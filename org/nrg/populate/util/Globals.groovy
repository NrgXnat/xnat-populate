package org.nrg.populate.util

import groovyx.net.http.HTTPBuilder
import groovyx.net.http.Method
import org.nrg.populate.enums.ExecutionMode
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
