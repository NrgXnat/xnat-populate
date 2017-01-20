package org.nrg.populate.xnat_managers

import com.fasterxml.jackson.databind.JsonNode
import groovyx.net.http.HTTPBuilder
import groovyx.net.http.Method
import org.nrg.populate.Scope
import org.nrg.populate.util.YamlUtils

class ScanManager extends XnatObjectManager {
    public ScanManager(HTTPBuilder restClient, Scope scope) {
        super(restClient, scope)
    }

    public handleScan(String scanLabel, JsonNode scan) {
        scope.setScan(scanLabel)
        def params = ['quality': (scan.has('quality') ? scan.usability : 'usable')]
        YamlUtils.addData(['xsiType', 'type', 'series_description', 'note'] as String[] , scan, params)
        restClient.request(Method.PUT) {
            uri.path = "/data/projects/${scope.project}/subjects/${scope.subject}/experiments/${scope.session}/scans/${scanLabel}"
            uri.query = params

            response.success = { resp ->
                println "Added/updated scan ${scanLabel} on session ${scope.session}..."
            }

            response.failure = { resp ->
                println "Could not add/update scan ${scanLabel} on session ${scope.session} due to ${resp.statusLine}"
            }
        }
        resourceManager.uploadResources(scan)
        scope.setScan(null)
    }
}
