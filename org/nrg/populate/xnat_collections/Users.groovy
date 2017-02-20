package org.nrg.populate.xnat_collections

import org.nrg.populate.util.Globals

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

    static boolean exists(String user) {
        users.contains(user)
    }

    static void addUserToGroup(String user, String group) {
        Globals.xnatClient.request(PUT) {
            uri.path = "/xapi/users/${user}/groups/${group}"
        }
    }

}
