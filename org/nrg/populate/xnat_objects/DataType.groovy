package org.nrg.populate.xnat_objects

class DataType {
    private String xsiType, code, singularName, pluralName

    DataType(String xsiType, String code, String singularName, String pluralName) {
        this.xsiType = xsiType
        this.code = code
        this.singularName = singularName
        this.pluralName = pluralName
    }

    DataType(String xsiType, String code, String singularName) {
        this(xsiType, code, singularName, "${singularName}s")
    }

    DataType(String session) {
        this("xnat:${session.toLowerCase()}SessionData", session.toUpperCase(), "${session.toUpperCase()} Session", "${session.toUpperCase()} Sessions")
    }

    DataType() {}

    String getXsiType() {
        return xsiType
    }

    void setXsiType(String xsiType) {
        this.xsiType = xsiType
    }

    String getCode() {
        return code
    }

    void setCode(String code) {
        this.code = code
    }

    String getSingularName() {
        return singularName
    }

    void setSingularName(String singularName) {
        this.singularName = singularName
    }

    String getPluralName() {
        return pluralName ?: "${singularName}s"
    }

    void setPluralName(String pluralName) {
        this.pluralName = pluralName
    }
}
