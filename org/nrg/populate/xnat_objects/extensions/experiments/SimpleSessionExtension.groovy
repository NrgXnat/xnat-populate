package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.populate.xnat_objects.experiments.SimpleSession

class SimpleSessionExtension extends ImagingSessionExtension {

    SimpleSessionExtension(SimpleSession simpleSession) {
        super(simpleSession)
    }

    @Override
    void create() {
        uploadSession()
    }

}
