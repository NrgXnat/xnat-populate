package org.nrg.populate.xnat_collections

import org.nrg.populate.util.Globals
import org.nrg.xnat.pojo.User

import static groovyx.net.http.ContentType.JSON
import static groovyx.net.http.Method.GET
import static groovyx.net.http.Method.PUT

class Users {

    public static List<String> users

    static List<String> queryFromXnat() {
        Globals.xnatClient.request(GET, JSON) {
            uri.path = "/xapi/users"
        } as List
    }

    static User constructDefault(String username) {
        new User(username).password(username).firstName('Sample').lastName('User').email('xnatselenium@gmail.com').verified(true).enabled(true)
    }
}
