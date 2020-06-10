package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession

class SecondarySubjectSessionExtension extends DefaultSessionExtension {

    SecondarySubjectSessionExtension(ImagingSession session) {
        super(session)
    }

    @Override
    void create(Project project, Subject subject) {
        final Project currentPrimaryProject = subject.project
        final Subject tempSubjectRecord = new Subject(project, xnatInterface.getAccessionNumber(subject.project(project)))
        super.create(project, tempSubjectRecord)
        project.removeSubject(tempSubjectRecord)
        subject.project(currentPrimaryProject)
    }

}
