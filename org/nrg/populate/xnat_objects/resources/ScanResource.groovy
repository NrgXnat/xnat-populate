package org.nrg.populate.xnat_objects.resources

class ScanResource extends Resource {

    protected String resourceUrl() {
        "/data/projects/${project}/subjects/${subject}/experiments/${experiment}/scans/${scan}"
    }

}
