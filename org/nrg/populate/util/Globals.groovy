package org.nrg.populate.util

import groovyx.net.http.HTTPBuilder
import org.nrg.populate.xnat_objects.Project

class Globals {

    public static String siteUrl
    public static HTTPBuilder xnatClient
    public static List<Project> projects

}
