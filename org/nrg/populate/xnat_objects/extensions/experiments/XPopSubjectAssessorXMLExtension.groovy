package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.populate.xnat_objects.extensions.XPopProjectSetupExtension
import org.nrg.xnat.interfaces.XnatInterface
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.SubjectAssessor
import org.nrg.xnat.pogo.extensions.subject_assessor.SubjectAssessorXMLExtension

class XPopSubjectAssessorXMLExtension extends SubjectAssessorXMLExtension {

    XPopSubjectAssessorXMLExtension(SubjectAssessor experiment) {
        super(experiment, null)
    }

    @Override
    void create(XnatInterface xnatInterface, Project project, Subject subject) {
        setAssessorXML(new File("${(project.extension as XPopProjectSetupExtension).dataPath}/${parentObject}.xml"))
        super.create(xnatInterface, project, subject)
        println("Successfully uploaded subject assessor: ${parentObject}")
    }

}
