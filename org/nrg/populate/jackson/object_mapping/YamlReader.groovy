package org.nrg.populate.jackson.object_mapping

import org.nrg.populate.jackson.modules.XPopYamlDeserializationModule

class YamlReader extends YamlObjectMapper {

    YamlReader() {
        super()
        registerModule(XPopYamlDeserializationModule.build())
    }

}
