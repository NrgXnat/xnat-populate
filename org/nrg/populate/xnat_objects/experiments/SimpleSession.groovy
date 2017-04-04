package org.nrg.populate.xnat_objects.experiments

import org.nrg.xnat.pojo.experiments.ImagingSession

class SimpleSession extends ImagingSession {

    SimpleSession(String session) {
        super(null, null, session)
    }

}
