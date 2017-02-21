package org.nrg.populate.xnat_objects.resources

class ProjectResource extends Resource {

    String resourceUrl() {
        "/data/projects/${project}"
    }

}