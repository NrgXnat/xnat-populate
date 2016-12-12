#!/usr/bin/env groovy
import org.nrg.populate.DataManager
import org.nrg.populate.XnatInteraction

@GrabResolver(name='NRG Repo', root='https://nrgxnat.jfrog.io/nrgxnat/libs-release')
@Grapes([
        @Grab(group='org.codehaus.groovy.modules.http-builder', module='http-builder', version='0.7.1'),
        @Grab(group='org.nrg', module='framework', version='1.7.0', transitive = false),
        @Grab(group='org.apache.httpcomponents', module='httpclient', version='4.2.5'),
        @Grab(group='org.apache.httpcomponents', module='httpmime', version='4.2.5'),
        @Grab(group='com.fasterxml.jackson.core', module='jackson-annotations', version='2.6.5'),
        @Grab(group='com.fasterxml.jackson.core', module='jackson-databind', version='2.6.5'),
        @Grab(group='com.fasterxml.jackson.dataformat', module='jackson-dataformat-yaml', version='2.6.5'),
        @Grab(group='com.fasterxml.jackson.datatype', module='jackson-datatype-hibernate4', version='2.6.5'), 
        @Grab(group='commons-net', module='commons-net', version='3.5'),
        @Grab(group='commons-beanutils', module='commons-beanutils', version='1.9.3') 
])

def cli = new CliBuilder(
        usage: 'groovy PopulateXnat.groovy -u adminUsername -p adminPassword -s siteUrl -d targetData',
        header: '\nParameters:\n',
        footer: 'The data parameter specifies a text file that contains newline separated data to populate XNAT (version 1.7 required).')

cli.with {
    h( longOpt: 'help', 'Usage Information', required: false)
    u( longOpt: 'user', 'Username', args: 1, required: true)
    p( longOpt: 'pass', 'Password', args: 1, required: true)
    s( longOpt: 'url', 'XNAT URL', args: 1, required: true)
    d( longOpt: 'data', 'List of data', args: 1, required: true)
    c( longOpt: 'clean', 'Delete projects matching data on start (DANGEROUS)', required: false)
    r( longOpt: 'refresh-data', 'Delete contents of ./data to grab all new data and metadata YAML', required: false)
    y( longOpt: 'refresh-yaml', 'Delete all YAML files in ./data and download new ones.', required: false)
    g( longOpt: 'config', 'YAML file to specify site config properties', args: 1, required: false)
    k( longOpt: 'insecure', 'Ignore SSL errors for dev/test environments.', required: false)
    su(longOpt: 'secure-users', 'Only add existing users to projects (new users will not be created)', required: false)
}
def params = cli.parse(args)
if (!params) return

DataManager dataManager = new DataManager(params.r, params.y, new File(params.data as String))
dataManager.clean()
dataManager.downloadData()

XnatInteraction xnat = new XnatInteraction(params.u, params.p, params.url, new File(params.data as String), params.k, params.config ?: null, params.su)
xnat.initialize()
xnat.configureXnat()
if (params.clean) xnat.fresh()
xnat.postData()
