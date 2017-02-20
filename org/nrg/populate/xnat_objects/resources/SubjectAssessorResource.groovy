package org.nrg.populate.xnat_objects.resources

class SubjectAssessorResource extends Resource {

    protected String resourceUrl() {
        "/data/projects/${project}/subjects/${subject}/experiments/${experiment}"
    }

}
