package org.nrg.populate.xnat_objects.extensions

import org.nrg.xnat.interfaces.XnatInterface
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.extensions.subject.SubjectQueryPutExtension

class DefaultSubjectExtension extends SubjectQueryPutExtension {

    DefaultSubjectExtension(Subject subject) {
        super(subject)
    }

    @Override
    void create(XnatInterface xnatInterface, Project project) {
        super.create(xnatInterface, project)
        println("Subject '${parentObject}' successfully created.")
    }

}
