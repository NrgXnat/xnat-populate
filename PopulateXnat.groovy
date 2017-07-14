#!/usr/bin/env groovy
import org.apache.commons.lang3.StringUtils
import org.nrg.populate.DataManager
import org.nrg.populate.Exporter
import org.nrg.populate.XnatDriver
import org.nrg.populate.util.Globals
import org.nrg.populate.util.YamlUtils
import org.nrg.populate.xnat_objects.SiteConfiguration

@GrabResolver(name='NRG Release Repo', root='https://nrgxnat.jfrog.io/nrgxnat/libs-release')
@GrabResolver(name='NRG Snapshot Repo', root='https://nrgxnat.jfrog.io/nrgxnat/libs-snapshot')
@Grapes([
        @Grab(group='org.nrg', module='xnat-pojos', version='2.0-SNAPSHOT'),
        @Grab(group='org.apache.commons', module='commons-lang3', version='3.5'),
        @Grab(group='org.codehaus.groovy.modules.http-builder', module='http-builder', version='0.7.1'),
        @Grab(group='org.apache.httpcomponents', module='httpclient', version='4.2.5'),
        @Grab(group='org.apache.httpcomponents', module='httpmime', version='4.2.5'),
        @Grab(group='com.fasterxml.jackson.core', module='jackson-annotations', version='2.8.2'),
        @Grab(group='com.fasterxml.jackson.core', module='jackson-databind', version='2.8.2'),
        @Grab(group='com.fasterxml.jackson.dataformat', module='jackson-dataformat-yaml', version='2.8.2'),
        @Grab(group='com.fasterxml.jackson.datatype', module='jackson-datatype-hibernate4', version='2.8.2'),
        @Grab(group='commons-net', module='commons-net', version='3.5'),
        @Grab(group='commons-beanutils', module='commons-beanutils', version='1.9.3'),
        @Grab(group='commons-io', module='commons-io', version='2.5'),
        @Grab(group='org.hibernate.javax.persistence', module='hibernate-jpa-2.1-api', version='1.0.0.Final'),
        @Grab(group='org.hibernate', module='hibernate-core', version='4.3.11.Final'),
        @GrabExclude('xml-apis:xml-apis')
])

cli = new CliBuilder(
        usage: 'groovy PopulateXnat.groovy -u adminUsername -p adminPassword -s siteUrl -d targetData',
        header: '\nParameters:\n',
        footer: 'The data parameter specifies a text file that contains newline separated data to populate XNAT (version 1.7 required).')

cli.with {
    h( longOpt: 'help', 'Usage Information', required: false)
    u( longOpt: 'user', 'Username for admin account', args: 1, required: true)
    p( longOpt: 'pass', 'Password for the user', args: 1, required: true)
    s( longOpt: 'url', 'XNAT URL', args: 1, required: true)
    d( longOpt: 'data', 'Text file containing list of projects to be uploaded (separated by newlines). allData.txt can be used to send all sample data. Alternatively, specify project list here where project IDs are separated by commas.', args: 1, required: true)
    c( longOpt: 'clean', 'Delete projects matching data on start (DANGEROUS)', required: false)
    r( longOpt: 'refresh-data', 'Delete contents of ./data to grab all new data and metadata YAML', required: false)
    y( longOpt: 'refresh-yaml', 'Delete all YAML files cached in ./data and use versions from sample_projects (if available)', required: false)
    g( longOpt: 'config', 'YAML file to specify site config properties', args: 1, required: false)
    k( longOpt: 'insecure', 'Ignore SSL errors for dev/test environments.', required: false)
    e( longOpt: 'export-mode', 'Specify to export projects in data list FROM XNAT instead of adding them TO XNAT.', required: false)
    w( longOpt: 'delay', 'Optional delay (in milliseconds) to wait between session imports', args: 1, required: false)
    m( longOpt: 'preemptive', 'Add this flag to force XNAT Populate to use preemptive basic auth. Useful when XNAT is open (login not required).', required: false)
    su(longOpt: 'secure-users', 'Only add existing users to projects (new users will not be created)', required: false)
}

if ('-h' in args || '--help' in args) {
    cli.usage()
    return
}

def params = cli.parse(args)
final String config = (params.config) ? params.config : null
final boolean refreshData = params.r as boolean
final boolean refreshYaml = params.y as boolean
final String data = params.d as String
final String user = params.u as String
final String pass = params.p as String
final String url = StringUtils.stripEnd(params.s as String, '/') + '/' // forcibly ensure trailing slash
final boolean clear = params.c as boolean
final boolean insecureSSL = params.k as boolean
final boolean secureUsers = params.su as boolean
final boolean exportMode = params.e as boolean
final boolean preemptive = params.m as boolean
Globals.siteUrl = url
Globals.delay = (params.w) ? params.w as int : 0

final List<String> projects = []
final File projectListFile = new File(data)
if (projectListFile.exists()) {
    println "Data file found: ${projectListFile}..."
    projects.addAll(projectListFile.readLines())
    projects.remove(null)
    projects.remove('')
    projects.remove(' ')
} else {
    println "Data file not found. Interpretting data input as uploading comma-separated list of projects: ${data}..."
    projects.addAll(data.split(","))
}

if (exportMode) {
    new Exporter(user, pass, url, insecureSSL, projects, preemptive).export()
} else {
    final SiteConfiguration siteConfiguration = (config) ? YamlUtils.deserializeYaml(config, SiteConfiguration.class) : new SiteConfiguration()
    final DataManager dataManager = new DataManager(refreshData, refreshYaml, projects)
    dataManager.clean()
    dataManager.downloadData()

    XnatDriver xnat = new XnatDriver(user, pass, url, insecureSSL, secureUsers, preemptive)
    xnat.initialize()
    xnat.checkPlugins()
    siteConfiguration.post()

    if (clear) xnat.fresh()
    xnat.postData()
    SiteConfiguration.restoreCsrf()
}
