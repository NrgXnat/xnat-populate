package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.xnat.interfaces.XnatInterface
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession

class SecondarySubjectSessionExtension extends DefaultSessionExtension {

    SecondarySubjectSessionExtension(ImagingSession session) {
        super(session)
    }

    @Override
    void create(XnatInterface xnatInterface, Project project, Subject subject) {
        final Project currentPrimaryProject = subject.project
        final Subject tempSubjectRecord = new Subject(project, xnatInterface.getAccessionNumber(subject.project(project)))
        super.create(xnatInterface, project, tempSubjectRecord)
        project.removeSubject(tempSubjectRecord)
        subject.project(currentPrimaryProject)
    }

}
