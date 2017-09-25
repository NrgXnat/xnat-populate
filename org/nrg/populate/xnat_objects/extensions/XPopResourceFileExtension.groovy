package org.nrg.populate.xnat_objects.extensions

import org.nrg.populate.util.Globals
import org.nrg.testing.CommonUtils
import org.nrg.xnat.pogo.extensions.ResourceFileExtension
import org.nrg.xnat.pogo.resources.Resource
import org.nrg.xnat.pogo.resources.ResourceFile
import org.nrg.xnat.rest.SerializationUtils

class XPopResourceFileExtension extends ResourceFileExtension {

    XPopResourceFileExtension(ResourceFile resourceFile) {
        super(Globals.xnatClient, resourceFile)
    }

    @Override
    File getJavaFile() {
        new File("${(parentObject.resourceFolder.extension as ResourcePathExtension).effectivePath}/${parentObject.name}")
    }

    void uploadTo(Resource resource) {
        xnatInterface.queryBase().queryParams(SerializationUtils.serializeToMap(parentObject)).multiPart(getJavaFile()).put(CommonUtils.formatUrl(xnatInterface.resourceFilesUrl(resource), parentObject.name.split('/').last())).then().assertThat().statusCode(200)
    }

}
