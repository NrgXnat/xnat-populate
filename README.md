# XNAT Populate

    $ groovy PopulateXnat.groovy -u adminUsername -p adminPassword -s siteUrl -d targetData
    Parameters:
     -c,--clean           Delete projects matching data on start (DANGEROUS)
     -d,--data <arg>      Text file containing list of projects to be uploaded (separated by newlines)
     -g,--config <arg>    YAML file to specify site config properties
     -h,--help            Usage Information
     -k,--insecure        Ignore SSL errors for dev/test environments.
     -p,--pass <arg>      Password
     -r,--refresh-data    Delete contents of ./data to grab all new data and
                          metadata YAML
     -s,--url <arg>       XNAT URL
     -su,--secure-users   Only add existing users to projects (new users will
                          not be created)
     -u,--user <arg>      Username
     -y,--refresh-yaml    Delete all YAML files in ./data and download new
                          ones.