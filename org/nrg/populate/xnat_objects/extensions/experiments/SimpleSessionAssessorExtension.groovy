package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.populate.xnat_objects.experiments.SimpleSessionAssessor

class SimpleSessionAssessorExtension extends SessionAssessorExtension {

    SimpleSessionAssessorExtension(SimpleSessionAssessor simpleAssessor) {
        super(simpleAssessor)
    }

    @Override
    void create() {
        upload()
    }

}
