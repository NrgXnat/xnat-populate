package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.databind.module.SimpleModule
import org.nrg.populate.xnat_objects.experiments.EmptySession
import org.nrg.xnat.pojo.Investigator
import org.nrg.xnat.pojo.Project
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.User
import org.nrg.xnat.pojo.experiments.ImagingSession
import org.nrg.xnat.pojo.experiments.Scan
import org.nrg.xnat.pojo.experiments.SessionAssessor
import org.nrg.xnat.pojo.resources.Resource
import org.nrg.xnat.pojo.resources.ResourceFile

class XnatSerializationModule {

    static SimpleModule build() {
        final SimpleModule module = new SimpleModule("XNAT_Serializers")

        module.addSerializer(Project, new ProjectSerializer())
        module.addSerializer(Subject, new SubjectSerializer())
        module.addSerializer(ImagingSession, new SessionSerializer())
        module.addSerializer(EmptySession, new EmptySessionSerializer())
        module.addSerializer(Scan, new ScanSerializer())
        module.addSerializer(SessionAssessor, new SessionAssessorSerializer())

        module.addSerializer(Resource, new ResourceSerializer())
        module.addSerializer(ResourceFile, new ResourceFileSerializer())

        module.addSerializer(User, new UserSerializer())
        module.addSerializer(Investigator, new InvestigatorSerializer())

        module
    }
}
