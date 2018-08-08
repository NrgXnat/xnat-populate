package org.nrg.populate.injector

import org.nrg.populate.injector.injectors.XPopAboutResourceSuppressor
import org.nrg.populate.injector.injectors.XPopDefaultUsersSuppressor
import org.nrg.populate.injector.injectors.XnatSimpleSessionInjector
import org.nrg.populate.injector.injectors.XnatTemplatizedScanContainerInjector
import org.nrg.populate.injector.injectors.XnatTemplatizedScanInjector
import org.nrg.populate.injector.injectors.XnatTemplatizedSessionContainerInjector

class InjectorRegistry {

    public static final Map<String, Class<XnatParserInjector>> INJECTORS = readInjectors()

    static XnatParserInjector find(String key) {
        final Class<XnatParserInjector> found = INJECTORS.get(key)
        (found == null) ? null : found.newInstance()
    }

    private static Map<String, Class<XnatParserInjector>> readInjectors() {
        final Map<String, Class<XnatParserInjector>> injectors = [:]
        readKey(injectors, XPopAboutResourceSuppressor)
        readKey(injectors, XPopDefaultUsersSuppressor)
        readKey(injectors, XnatSimpleSessionInjector)
        readKey(injectors, XnatTemplatizedSessionContainerInjector)
        readKey(injectors, XnatTemplatizedScanInjector)
        readKey(injectors, XnatTemplatizedScanContainerInjector)
        injectors
    }

    private static void readKey(Map<String, Class<XnatParserInjector>> map, Class<XnatParserInjector> injectorClass) {
        map << [(injectorClass.newInstance().injectorKey()) : injectorClass]
    }

}
