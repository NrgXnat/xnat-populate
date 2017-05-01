package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.databind.module.SimpleModule
import org.nrg.xnat.pojo.AnonScript
import org.nrg.xnat.pojo.Investigator
import org.nrg.xnat.pojo.Project
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.experiments.ImagingSession
import org.nrg.xnat.pojo.experiments.NonimagingAssessor
import org.nrg.xnat.pojo.experiments.Scan
import org.nrg.xnat.pojo.experiments.SessionAssessor
import org.nrg.xnat.pojo.resources.ProjectResource
import org.nrg.xnat.pojo.resources.ResourceFile
import org.nrg.xnat.pojo.resources.ScanResource
import org.nrg.xnat.pojo.resources.SessionAssessorResource
import org.nrg.xnat.pojo.resources.SubjectAssessorResource
import org.nrg.xnat.pojo.resources.SubjectResource

class XnatDeserializationModule {

    static SimpleModule build() {
        final SimpleModule module = new SimpleModule("XNAT_Deserializers")

        module.addDeserializer(AnonScript, new AnonScriptDeserializer())
        module.addDeserializer(Investigator, new InvestigatorDeserializer())

        module.addDeserializer(Project, new ProjectDeserializer())
        module.addDeserializer(Subject, new SubjectDeserializer())
        module.addDeserializer(ImagingSession, new ImagingSessionDeserializer())
        module.addDeserializer(NonimagingAssessor, new NonimagingAssessorDeserializer())
        module.addDeserializer(Scan, new ScanDeserializer())
        module.addDeserializer(SessionAssessor, new SessionAssessorDeserializer())

        module.addDeserializer(ProjectResource, new ResourceDeserializer(ProjectResource))
        module.addDeserializer(SubjectResource, new ResourceDeserializer(SubjectResource))
        module.addDeserializer(SubjectAssessorResource, new ResourceDeserializer(SubjectAssessorResource))
        module.addDeserializer(ScanResource, new ResourceDeserializer(ScanResource))
        module.addDeserializer(SessionAssessorResource, new ResourceDeserializer(SessionAssessorResource))
        module.addDeserializer(ResourceFile, new ResourceFileDeserializer())

        module
    }

}
