package org.nrg.populate.jackson.object_mapping

import org.nrg.populate.jackson.modules.XPopYamlExportSerializationModule
import org.nrg.xnat.jackson.mappers.YamlObjectMapper

class YamlWriter extends YamlObjectMapper {

    YamlWriter() {
        super()
        registerModule(XPopYamlExportSerializationModule.build())
    }

}
