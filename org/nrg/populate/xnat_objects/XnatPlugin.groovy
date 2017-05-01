package org.nrg.populate.xnat_objects

class XnatPlugin {
    String id
    String mavenGroupId
    String mavenArtifactId
    String sourceUrl

    XnatPlugin(String id, String mavenGroupId, String mavenArtifactId, String sourceUrl) {
        setId(id)
        setMavenGroupId(mavenGroupId)
        setMavenArtifactId(mavenArtifactId)
        setSourceUrl(sourceUrl)
    }

    boolean equals(o) {
        if (this.is(o)) return true
        if (getClass() != o.class) return false

        XnatPlugin that = (XnatPlugin) o

        if (id != that.id) return false

        return true
    }

    int hashCode() {
        return (id != null ? id.hashCode() : 0)
    }

}
