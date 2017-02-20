package org.nrg.populate.xnat_objects.resources

class SessionAssessorResource extends Resource {

    protected String resourceUrl() {
        "/data/projects/${project}/subjects/${subject}/experiments/${experiment}/assessors/${assessor}"
    }

}
