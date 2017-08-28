package org.nrg.populate.xnat_objects

import org.nrg.xnat.pogo.containers.Command
import org.nrg.xnat.pogo.containers.Wrapper

class ContainerRegistry {

    static final Map<String, Wrapper> KNOWN_WRAPPERS = [:]
    static final List<Command> KNOWN_COMMANDS = []

    static void registerWrapper(String uniqueAlias, Wrapper wrapper) {
        KNOWN_WRAPPERS[uniqueAlias] = wrapper
    }

}
