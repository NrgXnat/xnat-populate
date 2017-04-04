package org.nrg.populate.jackson.deserializers

import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import org.nrg.xnat.pojo.experiments.Experiment
import org.nrg.xnat.pojo.resources.Resource

abstract class ExperimentDeserializer<T extends Experiment> extends CustomDeserializer<T> {

    protected void setCommonFields(JsonNode experimentNode, T experiment, ObjectCodec codec, Class<? extends Resource> resourceClass) {
        setStringIfNonnull(experimentNode, 'label', experiment.&setLabel)
        setStringIfNonnull(experimentNode, 'xsiType', experiment.&setXsiType)
        setResources(experimentNode, codec, resourceClass, experiment.&setResources)
        setShares(experimentNode, codec, experiment.&setShares)
    }
}
