# XNAT Populate

This is a project that sends data to a 1.7+ [XNAT](http://xnat.org) server, mainly for testing, development, and demo purposes. A list of the data available to populate by default can be found in the [Cheat Sheet](xnat_populate_cheat_sheet.md).

## Prerequisites
XNAT Populate requires a groovy installation with Java 7+. Note that when running it for the first time, it may appear to hang for several minutes as it attempts to resolve all of the dependencies via Grape.

## Parameters/Usage
Run the project by simply invoking the main script
```
#!bash

$ groovy PopulateXnat.groovy <parameters>
```
The script has both optional parameters, and required parameters:

     Required:
       -u,--user <arg>      Username for admin account
       -p,--pass <arg>      Password for admin account
       -d,--data <arg>      Text file containing list of projects to be uploaded (separated by newlines). allData.txt can be used to send all sample data. Alternatively, you can specify a single project name instead of a text file to upload just that project.
       -s,--url <arg>       XNAT URL
     Optional:
       -c,--clean           Delete projects matching data on start (DANGEROUS)
       -e,--export-mode     Specify to export projects in data list FROM XNAT instead of adding them TO XNAT.
       -g,--config <arg>    YAML file to specify site config properties
       -h,--help            Usage Information
       -k,--insecure        Ignore SSL errors for dev/test environments.
       -r,--refresh-data    Delete contents of ./data to grab all new data and metadata YAML.
       -su,--secure-users   Only add existing users to projects (new users will not be created)
       -w,--delay <arg>     Optional delay (in milliseconds) to wait between session imports
       -y,--refresh-yaml    Delete all YAML files cached in ./data and use versions from sample_projects (if available).