package org.nrg.populate.xnat_objects.extensions.experiments

import org.nrg.populate.xnat_objects.extensions.ResourceExtension
import org.nrg.xnat.Extension
import org.nrg.xnat.pojo.experiments.Experiment

abstract class ExperimentExtension<T extends Experiment> implements Extension<Experiment> {

    T experiment

    ExperimentExtension(T experiment) {
        setExperiment(experiment)
        experiment.extension(this)
    }

    abstract void create()

    void uploadResources() {
        experiment.resources.each { resource ->
            (resource.extension as ResourceExtension).uploadResources()
        }
    }

}
