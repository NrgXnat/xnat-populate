package org.nrg.populate.xnat_collections

import groovyx.net.http.Method
import org.nrg.populate.util.Globals
import org.nrg.populate.util.SerializationUtils
import org.nrg.populate.xnat_objects.extensions.InvestigatorExtension
import org.nrg.xnat.pojo.Investigator

class Investigators {

    public static List<Investigator> fullListInvestigators

    static Investigator getByName(String firstName, String lastName) {
        fullListInvestigators.find { it.firstname == firstName && it.lastname == lastName }
    }

    static String getId(String firstName, String lastName) {
        (getByName(firstName, lastName).extension as InvestigatorExtension).id
    }

    static String getId(Investigator investigator) {
        getId(investigator.firstname, investigator.lastname)
    }

    static List<Investigator> queryAllFromXnat() {
        Globals.xnatClient.request(Method.GET) {
            uri.path = "/xapi/investigators"

            response.success = { resp, reader ->
                return SerializationUtils.deserializeList(reader as List, Investigator.class, false)
            }
        } as List<Investigator>
    }

}
