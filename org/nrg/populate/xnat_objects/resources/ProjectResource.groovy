package org.nrg.populate.xnat_objects.resources

class ProjectResource extends Resource {

    protected String resourceUrl() {
        "/data/projects/${project}"
    }

}