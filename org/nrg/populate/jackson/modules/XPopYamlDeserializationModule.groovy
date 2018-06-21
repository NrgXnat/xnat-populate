package org.nrg.populate.jackson.modules

import com.fasterxml.jackson.databind.module.SimpleModule
import org.nrg.populate.jackson.deserializers.*
import org.nrg.populate.xnat_objects.SiteConfiguration
import org.nrg.populate.xnat_objects.experiments.SimpleSession
import org.nrg.xnat.pogo.AnonScript
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Reconstruction
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.custom_variable.CustomVariableSet
import org.nrg.xnat.pogo.experiments.ImagingSession
import org.nrg.xnat.pogo.experiments.NonimagingAssessor
import org.nrg.xnat.pogo.experiments.Scan
import org.nrg.xnat.pogo.experiments.SessionAssessor
import org.nrg.xnat.pogo.resources.Resource
import org.nrg.xnat.pogo.resources.ResourceFile
import org.nrg.xnat.pogo.users.CustomUserGroup
import org.reflections.Reflections

class XPopYamlDeserializationModule {

    static SimpleModule build() {
        final SimpleModule module = new SimpleModule("XPop_Yaml_Deserializers")

        module.addDeserializer(SiteConfiguration, new XPopSiteConfigDeserializer())
        module.addDeserializer(AnonScript, new XPopAnonScriptDeserializer())
        module.addDeserializer(CustomUserGroup, new XPopCustomUserGroupDeserializer())

        module.addDeserializer(Project, new XPopProjectDeserializer())
        module.addDeserializer(Subject, new XPopSubjectDeserializer())
        module.addDeserializer(ImagingSession, new XPopImagingSessionDeserializer())
        module.addDeserializer(NonimagingAssessor, new XPopNonimagingAssessorDeserializer())
        module.addDeserializer(SimpleSession, new XPopSimpleSessionDeserializer())
        module.addDeserializer(Scan, new XPopScanDeserializer())
        module.addDeserializer(SessionAssessor, new XPopSessionAssessorDeserializer())
        module.addDeserializer(Reconstruction, new XPopReconstructionDeserializer())

        new Reflections("org.nrg.xnat.pogo.resources").getSubTypesOf(Resource).each { resourceClass ->
            module.addDeserializer(resourceClass, new XPopResourceDeserializer(resourceClass))
        }
        module.addDeserializer(ResourceFile, new XPopResourceFileDeserializer())
        module.addDeserializer(CustomVariableSet, new XPopCustomVariableSetDeserializer())

        module
    }

}
