package org.nrg.populate.jackson.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.enums.ExecutionMode
import org.nrg.populate.util.Globals
import org.nrg.populate.xnat_collections.Investigators
import org.nrg.xnat.pojo.Investigator
import org.nrg.xnat.pojo.Project

class ProjectSerializer extends CustomSerializer<Project> {

    @Override
    void serialize(Project value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject()

        // fields that depend if we're PUTting to XNAT (CREATE or ADD) or exporting from XNAT (EXPORT)
        switch (Globals.mode) {
            case ExecutionMode.CREATE:
            case ExecutionMode.ADD:
                writeStringFieldIfNonnull(gen, 'name', value.title)
                writeStringFieldIfNonnull(gen, 'secondary_ID', value.runningTitle)

                if (value.pi != null) {
                    gen.writeStringField('xnat:projectData/pi_xnat_investigatordata_id', Investigators.getId(value.pi))
                }

                if (!value.investigators.isEmpty()) {
                    value.investigators.eachWithIndex { Investigator investigator, int i ->
                        gen.writeStringField("xnat:projectData/investigators/investigator[${i + 1}]/xnat_investigatordata_id", Investigators.getId(investigator))
                    }
                }

                if (!value.aliases.isEmpty()) {
                    value.aliases.eachWithIndex{ String alias, int i ->
                        gen.writeStringField("xnat:projectData/aliases/alias[${i}]/alias", alias)
                    }
                }
                break
            case ExecutionMode.EXPORT:
                writeStringFieldIfNonnull(gen, 'id', value.id)
                writeStringFieldIfNonnull(gen, 'title', value.title)
                writeStringFieldIfNonnull(gen, 'runningTitle', value.runningTitle)
                writeListFieldIfNonempty(gen, 'aliases', value.aliases)
                writeObjectListIfNonempty(gen, 'subjects', value.subjects)
                if ((value.owners + value.members + value.collaborators).size() > 0) {
                    gen.writeObjectFieldStart('users')
                    writeListFieldIfNonempty(gen, 'owners', value.owners)
                    writeListFieldIfNonempty(gen, 'members', value.members)
                    writeListFieldIfNonempty(gen, 'collaborators', value.collaborators)
                    gen.writeEndObject()
                }
                writeObjectFieldIfNonnull(gen, 'pi', value.pi)
                writeListFieldIfNonempty(gen, 'investigators', value.investigators)
                writeXnatResources(gen, value.projectResources)
                break
            // TODO: anon
        }

        // fields exactly the same as in YAML versus PUT to XNAT
        writeStringFieldIfNonnull(gen, 'description', value.description)
        writeListAsSpacedString(gen, 'keywords', value.keywords)
        writeStringFieldIfNonnull(gen, 'accessibility', value.accessibility.toString())

        gen.writeEndObject()
    }

}
