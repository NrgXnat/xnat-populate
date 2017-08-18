package org.nrg.populate.xnat_objects

import com.fasterxml.jackson.annotation.JsonProperty
import com.jayway.restassured.http.ContentType
import org.nrg.populate.util.XMLUtils
import org.nrg.populate.xnat_collections.Pipelines
import org.nrg.populate.util.Globals
import org.nrg.populate.util.YamlUtils
import org.nrg.xnat.pogo.AnonScript
import org.nrg.xnat.pogo.DataType

import static org.nrg.populate.util.Globals.xnatClient

class SiteConfiguration {

    private Map<String, Map<String, String>> pipelineMaps
    private List<Pipeline> pipelines = []
    private AnonScript anonScript
    private final Map<String, String> siteConfig = [:]
    private List<DataType> dataTypes = []
    private List<String> searches = []

    List<Pipeline> getPipelines() {
        return pipelines
    }

    void setPipelines(Map<String, Map> maps) {
        pipelineMaps = maps ?: [:]
    }

    void readPipelines() {
        pipelineMaps.each { pipelineName, otherData ->
            final Pipeline pipeline = YamlUtils.deserializePipeline(pipelineName)
            if (otherData != null) {
                if (otherData.containsKey('path')) {
                    ['pipe:pipelineDetails.path', 'arc:project_descendant_pipeline.location', 'pipeline_path'].each { key ->
                        pipeline.put(key, otherData['path']) // insert value for 'path' for each of these keys
                    }
                }
                otherData.remove('path')
                pipeline.putAll(otherData)
            }
            pipelines << pipeline
            Pipelines.addPipeline(pipelineName, pipeline)
        }
    }

    AnonScript getAnonScript() {
        return anonScript
    }

    @JsonProperty('anon')
    void setAnonScript(AnonScript anonScript) {
        this.anonScript = anonScript
    }

    Map<String, String> getSiteConfig() {
        return siteConfig
    }

    @JsonProperty('siteConfig')
    void setSiteConfig(Map<String, String> config) {
        siteConfig.putAll(config)
    }

    List<DataType> getDataTypes() {
        return dataTypes
    }

    @JsonProperty('dataTypes')
    void setDataTypes(Map<String, Object> types) {
        if (types.containsKey('sessions')) {
            types['sessions'].each { session ->
                dataTypes << DataType.makeSessionDataType(session as String)
            }
            types.remove('sessions')
        }
        dataTypes.addAll(YamlUtils.deserializeMapList(types as Map, 'code', DataType))
    }

    List<String> getSearches() {
        return searches
    }

    void setSearches(List<String> searches) {
        this.searches = searches
    }

    static void restoreCsrf() {
        final SiteConfiguration restore = new SiteConfiguration()
        restore.siteConfig.put(Globals.CSRF, Globals.csrfRestore)
        restore.postConfig()
    }

    void post() {
        setCsrf()
        postConfig()
        postAnon()
        postPipelines()
        postDataTypes()
        postSearches()
    }

    private void setCsrf() {
        if (siteConfig.containsKey(Globals.CSRF)) {
            Globals.csrfRestore = siteConfig.get(Globals.CSRF)
        } else {
            Globals.csrfRestore = xnatClient.queryBase().get(xnatClient.formatXapiUrl("siteConfig/${Globals.CSRF}")).
                    then().assertThat().statusCode(200).and().extract().response().asString()
        }

        siteConfig.put(Globals.CSRF, 'false')
    }

    private void postConfig() {
        xnatClient.queryBase().contentType(ContentType.JSON).body(siteConfig).post(xnatClient.formatXapiUrl('siteConfig')).then().assertThat().statusCode(200)
        "Properties were successfully posted to /xapi/siteConfig"
    }

    private void postAnon() {
        if (anonScript != null) {
            xnatClient.enableSiteAnonScript()
            xnatClient.siteSiteAnonScript(anonScript)
        }
    }

    private void postPipelines() {
        readPipelines()
        pipelines.each { pipeline ->
            pipeline.addToSite()
        }
    }

    private void postDataTypes() {
        if (!dataTypes.isEmpty()) {
            final String genericDataType = new File('data_types/generic_data_type.yaml').text

            dataTypes.each { dataType ->
                final String dataTypeYaml = genericDataType.replace('$xsiType', dataType.xsiType).replace('$code', dataType.code).replace('$singularName', dataType.singularName).replace('$pluralName', dataType.pluralName)

                xnatClient.queryBase().contentType(ContentType.URLENC).formParams(YamlUtils.deserializeString(dataTypeYaml, Map)).post(xnatClient.formatXnatUrl('app/action/ElementSecurityWizard')).
                        then().assertThat().statusCode(200)
                println "Successfully set up data type: ${dataType.xsiType}..."
            }
        }
    }

    private void postSearches() {
        if (!searches.isEmpty()) {
            searches.each { search ->
                final String searchXML = XMLUtils.readXML("stored_searches/${search}.xml")

                xnatClient.queryBase().contentType(ContentType.XML).body(searchXML).put(xnatClient.formatRestUrl("search/saved/${search}")).then().assertThat().statusCode(200)

                println "Successfully added stored search: ${search}..."
            }
        }
    }

}
