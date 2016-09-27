#!/usr/bin/env groovy

@GrabResolver(name='NRG Repo', root='https://nrgxnat.artifactoryonline.com/nrgxnat/libs-release')
@Grapes([
        @Grab(group='org.codehaus.groovy.modules.http-builder', module='http-builder', version='0.7.1'),
        @Grab(group='org.nrg', module='framework', version='1.7.0'),
        @Grab(group='com.fasterxml.jackson.core', module='jackson-databind', version='2.6.5'),
        @Grab(group='commons-net', module='commons-net', version='3.3')
])

def cli = new CliBuilder(
        usage: 'populate_xnat.groovy -u adminUsername -p adminPassword -s siteUrl -t targetData',
        header: '\nParameters:\n',
        footer: 'The data parameter specifies a text file that contains newline separated data to populate XNAT (version 1.7 required).')

cli.with {
    h(longOpt: 'help', 'Usage Information', required: false)
    u(longOpt: 'user', 'Username', args: 1, required: true)
    p(longOpt: 'pass', 'Password', args: 1, required: true)
    s(longOpt: 'url', 'XNAT URL', args: 1, required: true)
    d(longOpt: 'data', 'List of data', args: 1, required: true)
    c(longOpt: 'clean', 'Delete all projects on start (DANGEROUS)', required: false)
}
def params = cli.parse(args)
if (!params) return

XnatInteraction xnat = new XnatInteraction(params.u, params.p, params.url, params.data)
if (params.clean) xnat.fresh()
xnat.downloadData()
xnat.postData()