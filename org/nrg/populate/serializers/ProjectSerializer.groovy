package org.nrg.populate.serializers

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import org.nrg.populate.xnat_collections.Investigators
import org.nrg.populate.xnat_objects.Investigator
import org.nrg.populate.xnat_objects.Project

class ProjectSerializer extends CustomSerializer<Project> {

    @Override
    void serialize(Project value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeStartObject()

        addStringPropertyIfNonnull(gen, 'name', value.title)
        addStringPropertyIfNonnull(gen, 'secondary_ID', value.runningTitle)
        addStringPropertyIfNonnull(gen, 'description', value.description)
        addStringPropertyIfNonnull(gen, 'keywords', value.keywords)
        addStringPropertyIfNonnull(gen, 'accessibility', value.accessibility.name)
        if (value.pi != null) {
            gen.writeStringField('xnat:projectData/pi_xnat_investigatordata_id', Investigators.getId(value.pi))
        }
        if (!value.investigators.isEmpty()) {
            value.investigators.eachWithIndex { Investigator investigator, int i ->
                gen.writeStringField("xnat:projectData/investigators/investigator[${i + 1}]/xnat_investigatordata_id", Investigators.getId(investigator))
            }
        }

        gen.writeEndObject()
    }

}
