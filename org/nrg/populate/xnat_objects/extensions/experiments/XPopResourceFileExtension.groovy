package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.populate.xnat_objects.extensions.ResourcePathExtension
import org.nrg.xnat.pogo.extensions.ResourceFileExtension
import org.nrg.xnat.pogo.resources.ResourceFile

class XPopResourceFileExtension extends ResourceFileExtension {

    XPopResourceFileExtension(ResourceFile resourceFile) {
        super(resourceFile)
    }

    @Override
    File getJavaFile() {
        new File("${(parentObject.resourceFolder.extension as ResourcePathExtension).effectivePath}/${parentObject.name}")
    }

}
