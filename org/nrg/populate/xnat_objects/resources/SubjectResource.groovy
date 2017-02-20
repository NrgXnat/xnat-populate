package org.nrg.populate.xnat_objects.resources

class SubjectResource extends Resource {

    protected String resourceUrl() {
        "/data/projects/${project}/subjects/${subject}"
    }

}
