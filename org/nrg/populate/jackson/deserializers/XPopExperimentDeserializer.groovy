package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.xnat.jackson.deserializers.ExperimentDeserializer
import org.nrg.xnat.pojo.DataType
import org.nrg.xnat.pojo.experiments.Experiment
import org.nrg.xnat.pojo.resources.Resource

abstract class XPopExperimentDeserializer<T extends Experiment> extends ExperimentDeserializer<T> {

    protected void setCommonFields(JsonNode experimentNode, T experiment, ObjectCodec codec, Class<? extends Resource> resourceClass) {
        setCommonFields(experimentNode, experiment)
        if (fieldNonnull(experimentNode, 'xsiType')) {
            final DataType dataType = new DataType().xsiType(experimentNode.get('xsiType').asText())
            experiment.setDataType(dataType)
        }
        setResources(experimentNode, codec, resourceClass, experiment.&setResources)
        new XPopShareDeserializer().setShares(experimentNode, experiment.&setShares)
    }
}
