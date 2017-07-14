package org.nrg.populate.jackson.object_mapping

import org.nrg.populate.jackson.modules.XPopExportSerializationModule

class YamlWriter extends YamlObjectMapper {

    YamlWriter() {
        super()
        registerModule(XPopExportSerializationModule.build())
    }

}
