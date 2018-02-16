package org.nrg.populate.jackson.object_mapping

import org.nrg.populate.jackson.modules.XPopYamlDeserializationModule
import org.nrg.xnat.jackson.mappers.YamlObjectMapper

class YamlReader extends YamlObjectMapper {

    YamlReader() {
        super()
        registerModule(XPopYamlDeserializationModule.build())
    }

}
