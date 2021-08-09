package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.xnat.interfaces.XnatInterface
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.SubjectAssessor
import org.nrg.xnat.pogo.extensions.subject_assessor.SubjectAssessorQueryPutExtension 

class DefaultSubjectAssessorExtension extends SubjectAssessorQueryPutExtension {

    DefaultSubjectAssessorExtension(SubjectAssessor experiment) {
        super(experiment)
    }

    @Override
    void create(XnatInterface xnatInterface, Project project, Subject subject) {
        super.create(xnatInterface, project, subject)
        println("Successfully uploaded subject assessor: ${parentObject}")
    }

}
