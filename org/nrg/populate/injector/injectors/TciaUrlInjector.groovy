package org.nrg.populate.injector.injectors

import org.nrg.populate.injector.XnatSessionInjector
import org.nrg.populate.tcia.LocalDicomMod
import org.nrg.populate.xnat_objects.extensions.experiments.TciaStudyExtension
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession

class TciaUrlInjector implements XnatSessionInjector {

    String tciaUrl

    @Override
    void injectData(Project project, Subject subject, ImagingSession session) {
        (session.extension as TciaStudyExtension).tciaStudyRequest.setLocalDicomMod(
                new LocalDicomMod(
                        mods: ['00084000': tciaUrl]
                )
        )
    }

}
