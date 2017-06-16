package org.nrg.populate.xnat_objects.extensions

import groovyx.net.http.ContentType
import groovyx.net.http.HTTPBuilder
import groovyx.net.http.Method
import org.nrg.populate.util.Globals
import org.nrg.xnat.pojo.AnonScript
import org.nrg.xnat.pojo.extensions.AnonScriptExtension

class ScriptExtension extends AnonScriptExtension {

    ScriptExtension(AnonScript script, String location, String locationData) {
        super(script, location, locationData)
    }

    @Override
    String readScriptFromFile() {
        script.contents = new File(locationData).text
        return script.contents
    }

    @Override
    String readScriptFromURL() {
        new HTTPBuilder(locationData).request(Method.GET) { req ->
            uri = locationData
            response.success = { resp, reader ->
                assert resp.statusLine.statusCode == 200
                println "Anon script found at URL: ${locationData}"
                script.contents = reader.text as String
                return script.contents
            }
        }
    }

    void uploadToSite() {
        upload('xapi/anonymize/site')
    }

    void uploadToProject(String project) {
        Globals.invalidateCachedSession()
        upload("xapi/anonymize/projects/${project}")
    }

    private void upload(String url) {
        Globals.xnatClient.request(Method.PUT, ContentType.TEXT) {
            uri.path = url
            body = script.getContents()

            response.success = { resp ->
                assert resp.statusLine.statusCode == 200
                println "PUT anonymization script to ${url}..."
            }

            response.failure = { resp ->
                println "Couldn't PUT anonymization script to ${url} due to ${resp.statusLine}"
            }
        }

        Globals.xnatClient.request(Method.PUT, ContentType.TEXT) {
            uri.path = "${url}/enabled"
            uri.query = ['enable' : 'true']
            send(ContentType.JSON, "") // It wants JSON but returns text. Putting content type in send explicitly is easy way to satisfy HTTPBuilder for the mismatch

            response.success = { resp ->
                assert resp.statusLine.statusCode == 200
                println "Enabled anonymization script for ${url}..."
            }

            response.failure = { resp ->
                println "Couldn't enable anonymization script for ${url} due to ${resp.statusLine}"
            }
        }
    }

}
