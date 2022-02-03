package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.populate.tcia.TciaProcessor
import org.nrg.populate.tcia.TciaSeries
import org.nrg.populate.tcia.TciaStudy
import org.nrg.populate.tcia.TciaStudyRequest
import org.nrg.xnat.interfaces.XnatInterface
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession

class TciaStudyExtension extends DefaultSessionExtension {

    TciaStudyRequest tciaStudyRequest
    boolean primary = true

    TciaStudyExtension(ImagingSession session) {
        super(session)
    }

    @Override
    void create(XnatInterface xnatInterface, Project project, Subject subject) {
        final TciaStudy study = new TciaStudy(studyInstanceUID : tciaStudyRequest.studyInstanceUID, series : tciaStudyRequest.seriesInstanceUIDs.collect { new TciaSeries(seriesInstanceUID : it) })
        new TciaProcessor().cacheStudyInProject(project, study, parentObject.label, tciaStudyRequest.localDicomMod)
        if (primary) {
            super.create(xnatInterface, project, subject)
        } else {
            new SecondarySubjectSessionExtension(parentObject as ImagingSession).create(xnatInterface, project, subject)
        }
    }

}
