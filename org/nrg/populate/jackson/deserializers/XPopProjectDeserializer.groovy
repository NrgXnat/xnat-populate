package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.nrg.populate.xnat_objects.extensions.ProjectExtension
import org.nrg.populate.xnat_objects.extensions.UserExtension
import org.nrg.xnat.jackson.deserializers.ProjectDeserializer
import org.nrg.xnat.pojo.AnonScript
import org.nrg.xnat.pojo.Investigator
import org.nrg.xnat.pojo.Project
import org.nrg.xnat.pojo.Subject
import org.nrg.xnat.pojo.User
import org.nrg.xnat.pojo.resources.ProjectResource

class XPopProjectDeserializer extends ProjectDeserializer {

    @Override
    Project deserialize(ObjectCodec codec, JsonNode node) throws IOException, JsonProcessingException {
        final Project project = super.deserialize(codec, node)
        final ProjectExtension extension = new ProjectExtension(project)

        setStringIfNonnull(node, 'id', project.&setId)
        setStringIfNonnull(node, 'runningTitle', project.&setRunningTitle)
        setStringIfNonnull(node, 'title', project.&setTitle)

        setSimpleStringList(node, 'aliases', project.&setAliases)
        setStringIfNonnull(node, 'accessibility', project.&setAccessibility)

        setObject(node, 'pi', codec, Investigator, project.&setPi)
        setObjectList(node, 'investigators', codec, Investigator, project.&setInvestigators)

        if (fieldNonnull(node, 'users')) {
            final JsonNode users = node.get('users')

            if (fieldNonnull(users, 'owners')) {
                project.setOwners(wrapUsernames(users.get('owners')))
            }

            if (fieldNonnull(users, 'members')) {
                project.setMembers(wrapUsernames(users.get('members')))
            }

            if (fieldNonnull(users, 'collaborators')) {
                project.setCollaborators(wrapUsernames(users.get('collaborators')))
            }
        }

        setResources(node, codec, ProjectResource, project.&setProjectResources)
        setMapList(node, 'subjects', codec, Subject, 'label', project.&setSubjects)
        setMapList(node, 'secondarySubjects', codec, Subject, 'label', project.&setSecondarySubjects)

        setObject(node, 'anon', codec, AnonScript, extension.&setAnonScript)
        setStringIfNonnull(node, 'src', extension.&setSrc)
        if (fieldNonnull(node, 'pipelines')) extension.setPipelineMaps((codec as ObjectMapper).readValue(node.get('pipelines').toString(), NESTED_STRING_MAP) as Map<String, Map<String, String>>)
        setSimpleStringList(node, 'pluginDependencies', extension.&setPluginDependencies)

        project
    }

    private wrapUsernames = { JsonNode userArrayNode ->
        userArrayNode.collect { user ->
            final User userObj = new User(user.asText())
            final UserExtension userExtension = new UserExtension(userObj)
            userObj
        }
    }
}
