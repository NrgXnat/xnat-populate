package org.nrg.populate.jackson.modules

import com.fasterxml.jackson.databind.module.SimpleModule
import org.nrg.populate.jackson.serializers.*
import org.nrg.populate.xnat_objects.experiments.NonImporterSession
import org.nrg.xnat.jackson.serializers.InvestigatorSerializer
import org.nrg.xnat.pogo.Investigator
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession
import org.nrg.xnat.pogo.experiments.Scan
import org.nrg.xnat.pogo.experiments.SessionAssessor
import org.nrg.xnat.pogo.resources.Resource
import org.nrg.xnat.pogo.resources.ResourceFile
import org.nrg.xnat.pogo.users.User

class XPopYamlExportSerializationModule {

    static SimpleModule build() {
        final SimpleModule module = new SimpleModule("XPOP_Export_Serializers")

        module.addSerializer(Project, new XPopExportProjectSerializer())
        module.addSerializer(Subject, new XPopExportSubjectSerializer())
        //module.addSerializer(ImagingSession, new XPopExportSessionSerializer())
        //module.addSerializer(NonImporterSession, new XPopExportNonImporterSessionSerializer())
        module.addSerializer(Scan, new XPopExportScanSerializer())
        //module.addSerializer(SessionAssessor, new XPopExportSessionAssessorSerializer())

        module.addSerializer(Resource, new XPopExportResourceSerializer())
        module.addSerializer(ResourceFile, new XPopExportResourceFileSerializer())

        module.addSerializer(User, new XPopExportUserSerializer())
        module.addSerializer(Investigator, new InvestigatorSerializer())

        module
    }

}
