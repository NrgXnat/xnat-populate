package org.nrg.populate

import groovyx.net.http.HTTPBuilder
import org.apache.http.entity.FileEntity

class RestManager {

    static HTTPBuilder buildClient(String username, String password, String url, boolean insecure, boolean forcePreemptive) {
        final HTTPBuilder restClient = new HTTPBuilder(url)
        if (insecure) restClient.ignoreSSLIssues()
        restClient.auth.basic(username, password)
        restClient.encoder.'application/zip' = this.&encodeZipFile
        restClient.parser.'text/uri-list' = restClient.parser.'text/plain'
        restClient.parser.'text/xml' = restClient.parser.'text/plain'
        restClient.parser.'application/zip' = restClient.parser.'application/octet-stream'
        if (forcePreemptive) restClient.setHeaders(['Authorization' : 'Basic ' + "${username}:${password}".bytes.encodeBase64().toString()]) // Hack for https://issues.xnat.org/browse/XNAT-4951
        restClient
    }

    private static FileEntity encodeZipFile(Object data) throws UnsupportedEncodingException {
        // Taken from http://agileice.blogspot.com/2009/08/groovy-restclient-and-putting-zip-files.html
        if (data instanceof File) {
            def entity = new FileEntity((File) data, "application/zip")
            entity.setContentType("application/zip")
            return entity
        } else {
            throw new IllegalArgumentException("Don't know how to encode ${data.class.name} as a zip file")
        }
    }
}
