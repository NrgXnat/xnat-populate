package org.nrg.populate.jackson.modules

import com.fasterxml.jackson.databind.module.SimpleModule
import org.nrg.populate.jackson.serializers.*
import org.nrg.populate.xnat_objects.experiments.EmptySession
import org.nrg.xnat.jackson.serializers.InvestigatorSerializer
import org.nrg.xnat.pojo.Investigator
import org.nrg.xnat.pojo.Project
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.User
import org.nrg.xnat.pojo.experiments.ImagingSession
import org.nrg.xnat.pojo.experiments.Scan
import org.nrg.xnat.pojo.experiments.SessionAssessor
import org.nrg.xnat.pojo.resources.Resource
import org.nrg.xnat.pojo.resources.ResourceFile

class XPopExportSerializationModule {

    static SimpleModule build() {
        final SimpleModule module = new SimpleModule("XPOP_Export_Serializers")

        module.addSerializer(Project, new XPopExportProjectSerializer())
        module.addSerializer(Subject, new XPopExportSubjectSerializer())
        module.addSerializer(ImagingSession, new XPopExportSessionSerializer())
        module.addSerializer(EmptySession, new XPopExportEmptySessionSerializer())
        module.addSerializer(Scan, new XPopExportScanSerializer())
        module.addSerializer(SessionAssessor, new XPopExportSessionAssessorSerializer())

        module.addSerializer(Resource, new XPopExportResourceSerializer())
        module.addSerializer(ResourceFile, new XPopExportResourceFileSerializer())

        module.addSerializer(User, new XPopExportUserSerializer())
        module.addSerializer(Investigator, new InvestigatorSerializer())

        module
    }

}
