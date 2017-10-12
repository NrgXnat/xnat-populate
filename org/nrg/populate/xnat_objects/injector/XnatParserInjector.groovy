package org.nrg.populate.xnat_objects.injector

import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode

interface XnatParserInjector {

    void initialize(ObjectCodec codec, JsonNode node)

    String injectorKey()

}