package org.nrg.populate.jackson.modules

import com.fasterxml.jackson.databind.module.SimpleModule
import org.nrg.populate.jackson.deserializers.*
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

class XPopYamlDeserializationModule {

    static SimpleModule build() {
        final SimpleModule module = new SimpleModule("XPop_Yaml_Deserializers")

        module.addDeserializer(AnonScript, new XPopAnonScriptDeserializer())
        module.addDeserializer(Investigator, new XPopInvestigatorDeserializer())

        module.addDeserializer(Project, new XPopProjectDeserializer())
        module.addDeserializer(Subject, new XPopSubjectDeserializer())
        module.addDeserializer(ImagingSession, new XPopImagingSessionDeserializer())
        module.addDeserializer(NonimagingAssessor, new XPopNonimagingAssessorDeserializer())
        module.addDeserializer(Scan, new XPopScanDeserializer())
        module.addDeserializer(SessionAssessor, new XPopSessionAssessorDeserializer())

        module.addDeserializer(ProjectResource, new XPopResourceDeserializer(ProjectResource))
        module.addDeserializer(SubjectResource, new XPopResourceDeserializer(SubjectResource))
        module.addDeserializer(SubjectAssessorResource, new XPopResourceDeserializer(SubjectAssessorResource))
        module.addDeserializer(ScanResource, new XPopResourceDeserializer(ScanResource))
        module.addDeserializer(SessionAssessorResource, new XPopResourceDeserializer(SessionAssessorResource))
        module.addDeserializer(ResourceFile, new XPopResourceFileDeserializer())

        module
    }

}
