package org.nrg.populate.jackson.object_mapping

import org.nrg.populate.jackson.modules.XPopYamlExportSerializationModule

class YamlWriter extends YamlObjectMapper {

    YamlWriter() {
        super()
        registerModule(XPopYamlExportSerializationModule.build())
    }

}
