package org.nrg.populate.xnat_objects.injector

import org.nrg.xnat.pogo.Project

interface XnatProjectInjector extends XnatParserInjector {

    void injectData(Project project)

}
