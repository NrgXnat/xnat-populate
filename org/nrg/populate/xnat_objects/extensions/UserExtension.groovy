package org.nrg.populate.xnat_objects.extensions

import org.nrg.populate.util.Globals
import org.nrg.populate.xnat_collections.Users
import org.nrg.xnat.Extension
import org.nrg.xnat.pojo.User

import static groovyx.net.http.Method.PUT

class UserExtension implements Extension<User> {

    User user

    UserExtension(User user) {
        setUser(user)
        user.extension(this)
    }

    boolean exists() {
        Users.users.contains(user.username)
    }

    void addToGroup(String group) {
        Globals.xnatClient.request(PUT) {
            uri.path = "/xapi/users/${user.username}/groups/${group}"
        }
    }


}
