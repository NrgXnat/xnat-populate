package org.nrg.populate.xnat_objects.experiments

class SimpleSession extends ImagingSession {

    SimpleSession(String session) {
        super(session)
    }

    @Override
    void create() {
        uploadSession()
    }

}
