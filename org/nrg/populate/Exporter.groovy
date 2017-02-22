package org.nrg.populate

import groovyx.net.http.HTTPBuilder

import static groovyx.net.http.Method.*
import static groovyx.net.http.ContentType.*

class Exporter {

    private HTTPBuilder restClient
    private List<String> projects

    Exporter(String username, String password, String url, boolean insecure, String projectListFile) {
        restClient = RestManager.buildClient(username, password, url, insecure)
        projects = new File(projectListFile).readLines()
        projects.remove(null)
        projects.remove('')
        projects.remove(' ')
    }

    void export() {
        projects.each { project ->
            restClient.request(GET) {
                uri.path = "/data/projects/${project}"
                uri.query = ['format' : 'json']

                response.success = { resp, reader ->
                    println resp
                    println reader
                }
            }
        }
    }

}
