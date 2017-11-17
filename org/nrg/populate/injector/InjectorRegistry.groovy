package org.nrg.populate.injector

import org.nrg.populate.injector.injectors.XnatSimpleSessionInjector
import org.nrg.populate.injector.injectors.XnatTemplatizedScanInjector

class InjectorRegistry {

    public static final Map<String, Class<XnatParserInjector>> INJECTORS = readInjectors()

    static XnatParserInjector find(String key) {
        final Class<XnatParserInjector> found = INJECTORS.get(key)
        (found == null) ? null : found.newInstance()
    }

    private static Map<String, Class<XnatParserInjector>> readInjectors() {
        final Map<String, Class<XnatParserInjector>> injectors = [:]
        readKey(injectors, XnatSimpleSessionInjector)
        readKey(injectors, XnatTemplatizedScanInjector)
        injectors
    }

    private static void readKey(Map<String, Class<XnatParserInjector>> map, Class<XnatParserInjector> injectorClass) {
        map << [(injectorClass.newInstance().injectorKey()) : injectorClass]
    }

}
