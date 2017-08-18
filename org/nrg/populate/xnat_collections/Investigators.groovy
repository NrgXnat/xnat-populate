package org.nrg.populate.xnat_collections

import org.nrg.xnat.pogo.Investigator

class Investigators {

    public static List<Investigator> fullListInvestigators

    static Investigator getByName(String firstName, String lastName) {
        fullListInvestigators.find { it.firstname == firstName && it.lastname == lastName }
    }

    static int getId(String firstName, String lastName) {
        getByName(firstName, lastName).xnatInvestigatordataId
    }

    static int getId(Investigator investigator) {
        getId(investigator.firstname, investigator.lastname)
    }


}
