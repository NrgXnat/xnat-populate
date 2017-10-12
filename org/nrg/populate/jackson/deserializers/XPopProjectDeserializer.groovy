package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.joda.time.LocalDate
import org.nrg.populate.xnat_objects.extensions.XPopProjectSetupExtension
import org.nrg.populate.xnat_objects.injector.XnatParserInjector
import org.nrg.populate.xnat_objects.injector.XnatProjectInjector
import org.nrg.populate.xnat_objects.injector.XnatSessionInjector
import org.nrg.populate.xnat_objects.injector.XnatSubjectInjector
import org.nrg.xnat.jackson.deserializers.ProjectDeserializer
import org.nrg.xnat.pogo.AnonScript
import org.nrg.xnat.pogo.Investigator
import org.nrg.xnat.pogo.Project
import org.nrg.xnat.pogo.Subject
import org.nrg.xnat.pogo.experiments.ImagingSession
import org.nrg.xnat.pogo.resources.ProjectResource
import org.nrg.xnat.pogo.users.CustomUserGroup
import org.nrg.xnat.pogo.users.User
import org.nrg.xnat.pogo.users.UserGroup
import org.nrg.xnat.pogo.users.UserGroups
import org.reflections.Reflections
import org.reflections.util.ClasspathHelper

class XPopProjectDeserializer extends ProjectDeserializer {

    @Override
    Project deserialize(ObjectCodec codec, JsonNode node) throws IOException, JsonProcessingException {
        final Project project = super.deserialize(codec, node)
        final XPopProjectSetupExtension extension = new XPopProjectSetupExtension(project)

        setStringIfNonnull(node, 'id', project.&setId)
        setStringIfNonnull(node, 'runningTitle', project.&setRunningTitle)
        setStringIfNonnull(node, 'title', project.&setTitle)

        setSimpleStringList(node, 'aliases', project.&setAliases)
        setStringIfNonnull(node, 'accessibility', project.&setAccessibility)

        setObject(node, 'pi', codec, Investigator, project.&setPi)
        setObjectList(node, 'investigators', codec, Investigator, project.&setInvestigators)

        setMapList(node, 'customUserGroups', codec, CustomUserGroup, 'name', project.&setCustomUserGroups)

        if (fieldNonnull(node, 'users')) {
            final JsonNode users = node.get('users')

            users.fields().each { entry ->
                final String groupString = entry.key
                UserGroup group
                if (groupString == 'owners') {
                    group = UserGroups.OWNER
                } else if (groupString == 'members') {
                    group = UserGroups.MEMBER
                } else if (groupString == 'collaborators') {
                    group = UserGroups.COLLABORATOR
                } else {
                    group = project.customUserGroups.find { it.name == groupString }
                }

                project.users.put(group, wrapUsernames(entry.value))
            }
        }

        setResources(node, codec, ProjectResource, project.&setProjectResources)
        setMapList(node, 'subjects', codec, Subject, 'label', project.&setSubjects)
        setMapList(node, 'secondarySubjects', codec, Subject, 'label', project.&setSecondarySubjects)

        setObject(node, 'anon', codec, AnonScript, extension.&setAnonScript)
        setStringIfNonnull(node, 'src', extension.&setSrc)
        if (fieldNonnull(node, 'pipelines')) extension.setPipelineMaps((codec as ObjectMapper).readValue(node.get('pipelines').toString(), NESTED_STRING_MAP) as Map<String, Map<String, String>>)
        setSimpleStringList(node, 'pluginDependencies', extension.&setPluginDependencies)
        setSimpleStringList(node, 'enableWrappers', extension.&setRequiredCommandWrappers)
        if (fieldNonnull(node, 'lastUpdated')) {
            extension.setLastUpdated(new LocalDate(node.get('lastUpdated').asText()))
        }

        if (fieldNonnull(node, 'injectors')) {
            final JsonNode injectors = node.get('injectors')
            final List<XnatProjectInjector> projectInjectors = []
            final List<XnatSubjectInjector> subjectInjectors = []
            final List<XnatSessionInjector> sessionInjectors = []
            injectors.fields().each { entry ->
                final XnatParserInjector injector = new Reflections(ClasspathHelper.forPackage('org.nrg.populate.xnat_objects.injector')).getSubTypesOf(XnatParserInjector).find {
                    !it.isInterface() && it.newInstance().injectorKey() == entry.key
                }.newInstance()
                injector.initialize(codec, entry.value)
                if (injector instanceof XnatProjectInjector) {
                    projectInjectors << injector
                } else if (injector instanceof XnatSubjectInjector) {
                    subjectInjectors << injector
                } else if (injector instanceof XnatSessionInjector) {
                    sessionInjectors << injector
                }
            }

            projectInjectors.each { injector ->
                injector.injectData(project)
            }

            if (!subjectInjectors.isEmpty() || !sessionInjectors.isEmpty()) {
                project.subjects.each { subject ->
                    subjectInjectors.each { injector ->
                        injector.injectData(project, subject)
                    }
                    if (!sessionInjectors.isEmpty()) {
                        subject.experiments.findAll { it instanceof ImagingSession }.each { session ->
                            sessionInjectors.each { injector ->
                                injector.injectData(project, subject, session as ImagingSession)
                            }
                        }
                    }
                }
            }
        }

        if (fieldNonnull(node, 'parallelization')) {
            node.get('parallelization').each {
                switch (it.asText()) {
                    case 'subjects':
                        project.enableSubjectParallelization()
                        break
                    case 'subject_assessors':
                        project.enableSubjectAssessorParallelization()
                        break
                    case 'session_assessors':
                        project.enableSessionAssessorParallelization()
                        break
                    case 'scans':
                        project.enableScanParallelization()
                        break
                    default:
                        println "Unknown parallelization option: ${it}"
                }
            }
        }

        project
    }

    private wrapUsernames = { JsonNode userArrayNode ->
        userArrayNode.collect { user ->
            new User(user.asText())
        }
    }

}
