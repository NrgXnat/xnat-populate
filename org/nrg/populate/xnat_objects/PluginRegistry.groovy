package org.nrg.populate.xnat_objects

class PluginRegistry {

    static final String XNAT_MAVEN_SERVER = 'https://nrgxnat.jfrog.io/nrgxnat'
    static final XnatPlugin CONTAINER_SERVICE = new XnatPlugin('containers', 'org.nrg', 'containers', 'https://github.com/NrgXnat/container-service')
    static final List<XnatPlugin> KNOWN_PLUGINS = [
            new XnatPlugin('nrg_plugin_freesurfercommon', 'org.nrg.xnat.plugin', 'freesurfer-common', 'https://bitbucket.org/nrg_customizations/nrg_plugin_freesurfercommon'),
            new XnatPlugin('radreadPlugin'              , 'org.nrg.xnat.plugin', 'rad-read'         , 'https://bitbucket.org/nrg_customizations/nrg_plugin_radread'),
            new XnatPlugin('nrg_plugin_wmh'             , 'org.nrg.xnat.plugin', 'wmh'              , 'https://bitbucket.org/nrg_customizations/nrg_plugin_wmh'),
            new XnatPlugin('nihcc-xnat'                 , 'org.nrg.xnat.plugin', 'nihcc'            , 'https://bitbucket.org/cmoore01/nihcc-xnat-plugin'),
            CONTAINER_SERVICE
    ]

    static XnatPlugin lookupPlugin(String id) {
        KNOWN_PLUGINS.find { plugin ->
            plugin.id == id
        }
    }

}
