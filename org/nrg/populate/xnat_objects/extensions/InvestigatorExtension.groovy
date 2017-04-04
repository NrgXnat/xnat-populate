package org.nrg.populate.xnat_objects.extensions

import org.nrg.populate.util.Globals
import org.nrg.populate.util.SerializationUtils
import org.nrg.xnat.Extension
import org.nrg.xnat.pojo.Investigator

import static groovyx.net.http.ContentType.JSON
import static groovyx.net.http.Method.POST

class InvestigatorExtension implements Extension<Investigator> {

    String id
    Investigator investigator

    InvestigatorExtension(Investigator investigator) {
        setInvestigator(investigator)
        investigator.extension(this)
    }

    void create() {
        println "Creating XNAT project investigator '${investigator.firstname} ${investigator.lastname}'..."
        Globals.xnatClient.request(POST, JSON) { req ->
            uri.path = '/xapi/investigators'
            body = SerializationUtils.serializeToMap(investigator)
        }
    }

}
