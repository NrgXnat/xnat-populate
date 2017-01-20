package org.nrg.populate.xnat_managers;

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.node.TextNode;
import groovyx.net.http.HTTPBuilder;
import org.nrg.populate.Scope
import org.nrg.populate.util.YamlUtils

import static groovyx.net.http.ContentType.URLENC
import static groovyx.net.http.Method.POST;

public class DataTypeManager extends XnatObjectManager {

    private JsonNode dataTypes
    private final String genericYaml

    public DataTypeManager(HTTPBuilder restClient, Scope scope, JsonNode dataTypes) {
        super(restClient, scope)
        this.dataTypes = dataTypes
        genericYaml = new File('data_types/generic_data_type.yaml').getText('UTF-8')
    }

    void setupDataTypes() {
        if (dataTypes.has('sessions')) {
            for (TextNode session in dataTypes.sessions) {
                final String code = session.asText().toUpperCase()
                final String singularName = "${code} Session"
                final String pluralName = "${singularName}s"
                final String xsiType = "xnat:${code.toLowerCase()}SessionData"
                setupDataType(xsiType, code, singularName, pluralName)
            }
        }

        for (Map.Entry<String, JsonNode> dataTypeEntry in dataTypes.fields()) {
            final String dataType = dataTypeEntry.key
            if (!dataType.equals('sessions')) {
                final JsonNode dataTypeValues = dataTypeEntry.value
                final String xsiType = dataTypeValues.xsiType.asText()
                final String code = dataTypeValues.code.asText()
                final String singularName = dataTypeValues.singularName.asText()
                final String pluralName = dataTypeValues.has('pluralName') ? dataTypeValues.pluralName : "${singularName}s"
                setupDataType(xsiType, code, singularName, pluralName)
            }
        }
    }

    void setupDataType(String xsiType, String code, String singularName, String pluralName) {
        String datatypeYaml = genericYaml.replace('$xsiType', xsiType).replace('$code', code).replace('$singularName', singularName).replace('$pluralName', pluralName)
        restClient.request(POST) { req ->
            uri.path = '/app/action/ElementSecurityWizard'
            send URLENC, YamlUtils.jsonToStringMap(YamlUtils.getYaml(datatypeYaml))

            response.success = { resp, reader ->
                println "Successfully set up data type: ${xsiType}..."
            }
        }
    }

}
