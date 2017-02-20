package org.nrg.populate.xnat_objects

class Pipeline {

    private String name
    private Map<String, String> properties = new HashMap<>()

    Pipeline(String name, Map<String, String> properties) {
        this.name = name
        if (properties != null) this.properties.putAll(properties)
    }

    String getName() {
        return name
    }

    void setName(String name) {
        this.name = name
    }

    Map<String, String> getProperties() {
        return properties
    }

    void setProperties(Map<String, String> properties) {
        this.properties = properties
    }

    void put(String property, String value) {
        properties[property] = value
    }

    void putAll(Map<String, String> additionalProperties) {
        properties.putAll(additionalProperties)
    }

    Pipeline deepCopy() {
        new Pipeline(name, properties)
    }
}
