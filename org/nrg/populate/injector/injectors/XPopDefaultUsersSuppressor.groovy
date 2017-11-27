package org.nrg.populate.injector.injectors

import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.populate.injector.XnatProjectInjector
import org.nrg.populate.util.Globals
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.users.UserGroup
import org.nrg.xnat.pogo.users.UserGroups

class XPopDefaultUsersSuppressor implements XnatProjectInjector {

    private ObjectCodec codec

    @Override
    void initialize(ObjectCodec codec, JsonNode node) {
        this.codec = codec
    }

    @Override
    String injectorKey() {
        'suppress_xpop_users'
    }

    @Override
    void injectData(Project project, JsonNode projectNode) {
        boolean ownerExplicitlyAdded = false
        boolean memberExplicitlyAdded = false
        boolean collaboratorExplicitlyAdded = false
        if (projectNode.has('users')) {
            final JsonNode users = projectNode.get('users')
            ownerExplicitlyAdded = (hasDefaultUser(users, 'owner'))
            memberExplicitlyAdded = (hasDefaultUser(users, 'member'))
            collaboratorExplicitlyAdded = (hasDefaultUser(users, 'collaborator'))
        }
        if (!ownerExplicitlyAdded) {
            project.owners.remove(project.owners.find { it.username == 'owner' })
        }
        if (!memberExplicitlyAdded) {
            project.members.remove(project.members.find { it.username == 'member' })
        }
        if (!collaboratorExplicitlyAdded) {
            project.collaborators.remove(project.collaborators.find { it.username == 'collaborator' })
        }
    }

    private boolean hasDefaultUser(JsonNode users, String username) {
        final String groupName = "${username}s"
        users.has(groupName) && users.get(groupName).any { it.asText() == username }
    }

}
