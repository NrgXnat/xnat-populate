package org.nrg.populate.xnat_objects

import groovyx.net.http.ContentType
import groovyx.net.http.HTTPBuilder
import groovyx.net.http.Method
import org.nrg.populate.util.Globals

class Anonymization {

    private ScriptLocation location
    private String data

    private enum ScriptLocation {
        FILE ('file'),
        URL  ('url')

        private final String location

        ScriptLocation(String location) {
            this.location = location
        }

        static ScriptLocation get(String location) {
            for (ScriptLocation possibleLocation : values()) {
                if (possibleLocation.location == location) {
                    return possibleLocation
                }
            }
            return null
        }
    }

    Anonymization(String location, String data) {
        this.location = ScriptLocation.get(location)
        this.data = data
    }

    Anonymization(Map<String, String> anonSingletonMap) {
        this(anonSingletonMap.keySet()[0], anonSingletonMap[anonSingletonMap.keySet()[0]])
    }

    private String readScript() {
        switch (location) {
            case ScriptLocation.FILE:
                return new File(data).text
            case ScriptLocation.URL:
                new HTTPBuilder(data).request(Method.GET) { req ->
                    uri = data
                    response.success = { resp, reader ->
                        assert resp.statusLine.statusCode == 200
                        println "Anon script found at URL: ${data}"
                        return reader.text
                    }
                }
        }
    }

    void uploadToSite() {
        upload('/xapi/anonymize/site')
    }

    void uploadToProject(String project) {
        upload("/xapi/anonymize/projects/${project}")
    }

    private void upload(String url) {
        Globals.xnatClient.request(Method.PUT, ContentType.TEXT) {
            uri.path = url
            body = readScript()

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