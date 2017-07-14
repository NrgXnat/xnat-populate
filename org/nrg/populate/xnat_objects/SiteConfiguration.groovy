package org.nrg.populate.xnat_objects

import com.fasterxml.jackson.annotation.JsonProperty
import org.nrg.populate.util.XMLUtils
import org.nrg.populate.xnat_collections.Pipelines
import org.nrg.populate.util.Globals
import org.nrg.populate.util.SerializationUtils
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_objects.extensions.ScriptExtension
import org.nrg.xnat.pojo.AnonScript
import org.nrg.xnat.pojo.DataType

import static groovyx.net.http.ContentType.*
import static groovyx.net.http.Method.*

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
                dataTypes << new DataType(session as String)
            }
            types.remove('sessions')
        }
        dataTypes.addAll(SerializationUtils.deserializeMapList(types as Map, 'code', DataType.class, Globals.XPOP_YAML_READER))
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
            Globals.xnatClient.request(GET, JSON) {
                uri.path = "xapi/siteConfig/${Globals.CSRF}"

                response.success = { resp, reader ->
                    Globals.csrfRestore = reader as String
                }
            }
        }

        siteConfig.put(Globals.CSRF, 'false')
    }

    private void postConfig() {
        Globals.xnatClient.request(POST, JSON) {
            uri.path = 'xapi/siteConfig'
            body = siteConfig

            response.success = {
                assert it.statusLine.statusCode == 200
                println "Properties were successfully posted to /xapi/siteConfig"
            }

            response.failure = {
                println "Could not post properties to /xapi/siteConfig due to: ${it.statusLine}"
            }
        }
    }

    private void postAnon() {
        if (anonScript != null) {
            (anonScript.extension as ScriptExtension).uploadToSite()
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
            final String genericDataType = new File('data_types/generic_data_type.yaml').getText('UTF-8')

            dataTypes.each { dataType ->
                final String dataTypeYaml = genericDataType.replace('$xsiType', dataType.xsiType).replace('$code', dataType.code).replace('$singularName', dataType.singularName).replace('$pluralName', dataType.pluralName)

                Globals.xnatClient.request(POST) {
                    uri.path = 'app/action/ElementSecurityWizard'
                    send(URLENC, YamlUtils.deserializeString(dataTypeYaml, Map.class))

                    response.success = { resp, reader ->
                        println "Successfully set up data type: ${dataType.xsiType}..."
                    }
                }
            }
        }
    }

    private void postSearches() {
        if (!searches.isEmpty()) {
            searches.each { search ->
                final String searchXML = XMLUtils.readXML("stored_searches/${search}.xml")

                Globals.xnatClient.request(PUT) {
                    uri.path = "data/search/saved/${search}"

                    send(XML, searchXML)

                    response.success = { resp, reader ->
                        println "Successfully added stored search: ${search}..."
                    }
                }
            }
        }
    }

}
