package org.nrg.populate.util

import groovyx.net.http.HTTPBuilder
import org.nrg.populate.enums.ExecutionMode
import org.nrg.xnat.pojo.Project

class Globals {

    public static String siteUrl
    public static HTTPBuilder xnatClient
    public static List<Project> projects
    public static ExecutionMode mode = ExecutionMode.CREATE
    public static final AntBuilder antBuilder = new AntBuilder()

    static Project projectLookup(String projectId) {
        projects.find { it.id == projectId }
    }

}
