package org.nrg.populate.xnat_objects

import com.jayway.restassured.http.ContentType
import org.nrg.populate.util.Globals
import org.nrg.populate.util.XMLUtils
import org.nrg.populate.xnat_collections.Pipelines
import org.nrg.populate.util.YamlUtils
import org.nrg.xnat.pogo.AnonScript
import org.nrg.xnat.pogo.DataType
import org.nrg.xnat.pogo.containers.Image
import org.nrg.xnat.pogo.containers.Wrapper
import org.nrg.xnat.pogo.events.Subscription

import static org.nrg.populate.util.Globals.xnatClient

class SiteConfiguration {

    Map<String, Map<String, String>> pipelineMaps = [:]
    private List<Pipeline> pipelines = []
    AnonScript anonScript
    Map<String, String> siteConfig = [:]
    List<DataType> dataTypes = []
    List<String> searches = []
    List<Image> images = []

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

    void post() {
        postConfig()
        postAnon()
        postPipelines()
        postDataTypes()
        postSearches()
        pullImages()
    }

    private void postConfig() {
        if (!siteConfig.isEmpty()) {
            xnatClient.queryBase().contentType(ContentType.JSON).body(siteConfig).post(xnatClient.formatXapiUrl('siteConfig')).then().assertThat().statusCode(200)
            println("Properties were successfully posted to /xapi/siteConfig")
        }
    }

    private void postAnon() {
        if (anonScript != null) {
            xnatClient.enableSiteAnonScript()
            xnatClient.setSiteAnonScript(anonScript)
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

                xnatClient.requestWithCsrfToken().contentType(ContentType.URLENC).formParams(YamlUtils.deserializeString(dataTypeYaml, Map)).post(xnatClient.formatXnatUrl('app/action/ElementSecurityWizard')).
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

    private void pullImages() {
        if (!images.isEmpty()) {
            if (xnatClient.queryBase().get(xnatClient.formatXapiUrl('plugins')).jsonPath().getList('collect { it.key }').contains(PluginRegistry.CONTAINER_SERVICE.id)) {
                List<Map> knownCommands = readKnownCommands()
                List<String> knownImages = readKnownImages()

                final List<Image> problemImages, satisfiedImages
                (problemImages, satisfiedImages) = images.split { image -> // problematic := images that have at least one command that isn't recognized
                    image.commands.any { command ->
                        !knownCommands.any { it.image == image.toString() && it.name == command.name }
                    }
                }
                satisfiedImages.each { image ->
                    "Required container image ${image} is already installed..."
                }
                problemImages.each { image ->
                    final String imageTag = image.toString()
                    if (imageTag in knownImages) {
                        println "At least one required command was missing from image ${imageTag}. Attempting to regenerate commands from image directly..."
                        xnatClient.queryBase().queryParam('image', imageTag).post(xnatClient.formatXapiUrl('/docker/images/save')).then().assertThat().statusCode(200)
                    } else {
                        println "Installing required container image ${imageTag}..."
                        xnatClient.queryBase().queryParam('save-commands', true).queryParam('image', imageTag).post(xnatClient.formatXapiUrl('/docker/pull')).then().assertThat().statusCode(200)
                    }
                }

                if (!problemImages.isEmpty()) {
                    knownCommands = readKnownCommands()
                    knownImages = readKnownImages()
                }

                images.each { image ->
                    final String imageTag = image.toString()
                    image.commands.each { command ->
                        final Map commandMap = knownCommands.find { it.image == imageTag && it.name == command.name }
                        command.id(commandMap.get('id') as int)
                        ContainerRegistry.KNOWN_COMMANDS << command
                        command.wrappers.each { wrapper ->
                            wrapper.id(commandMap.get('xnat').find { it.name == wrapper.name }.get('id') as int)
                            ContainerRegistry.KNOWN_WRAPPERS.put(wrapper.uniqueAlias, wrapper)
                            println "Found command wrapper ${wrapper.name} (unique alias '${wrapper.uniqueAlias}')."
                        }
                    }
                }

                Globals.projects.each { project ->
                    project.subscriptions.removeAll { subscription ->
                        if (subscription.actionKey.startsWith(Subscription.COMMAND_ACTION_PROVIDER)) {
                            final String requestedCommand = subscription.actionKey.split(':')[1]
                            final Wrapper wrapper = ContainerRegistry.KNOWN_WRAPPERS.get(requestedCommand)
                            if (wrapper == null) {
                                println "I don't know of a command identified by ${requestedCommand}. The Event subscription for project ${project} that requested to use this command will be omitted."
                                return true
                            } else {
                                subscription.setActionKey("${Subscription.COMMAND_ACTION_PROVIDER}:${wrapper.id}")
                                return false
                            }
                        } else {
                            return false
                        }
                    }
                }
            } else {
                println "The site configuration specifies container images to pull, but the Container Service plugin for XNAT doesn't seem to be installed. Container launches will not succeed correctly."
            }
        }
    }

    private List<Map> readKnownCommands() {
        xnatClient.queryBase().get(xnatClient.formatXapiUrl('commands')).then().assertThat().statusCode(200).and().extract().response().jsonPath().getList('')
    }

    private List<String> readKnownImages() {
        xnatClient.queryBase().get(xnatClient.formatXapiUrl('docker/images')).then().assertThat().statusCode(200).and().extract().response().jsonPath().getList('collect { it.tags }.flatten()')
    }

}
