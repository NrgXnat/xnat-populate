package org.nrg.populate.xnat_objects

import com.fasterxml.jackson.annotation.JsonProperty
import org.nrg.populate.util.Globals
import org.nrg.populate.util.SerializationUtils

import static groovyx.net.http.ContentType.JSON
import static groovyx.net.http.Method.GET
import static groovyx.net.http.Method.POST

class Investigator {

    private String title = ""
    private String firstname
    private String lastname
    private String id

    String getTitle() {
        return title
    }

    void setTitle(String title) {
        this.title = title
    }

    String getFirstname() {
        return firstname
    }

    void setFirstname(String firstname) {
        this.firstname = firstname
    }

    String getLastname() {
        return lastname
    }

    void setLastname(String lastname) {
        this.lastname = lastname
    }

    String getId() {
        return id
    }

    @JsonProperty('xnatInvestigatordataId')
    void setId(String id) {
        this.id = id
    }

    void create() {
        println "Creating XNAT project investigator '${firstname} ${lastname}'..."
        Globals.xnatClient.request(POST, JSON) { req ->
            uri.path = '/xapi/investigators'
            body = this
        }
    }

    boolean equals(o) {
        if (this.is(o)) return true
        if (getClass() != o.class) return false

        Investigator that = (Investigator) o

        if (firstname != that.firstname) return false
        if (lastname != that.lastname) return false
        if (title != that.title) return false

        return true
    }

    int hashCode() {
        int result
        result = (title != null ? title.hashCode() : 0)
        result = 31 * result + (firstname != null ? firstname.hashCode() : 0)
        result = 31 * result + (lastname != null ? lastname.hashCode() : 0)
        return result
    }
}