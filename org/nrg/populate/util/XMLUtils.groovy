package org.nrg.populate.util

class XMLUtils {

    static String readXML(String filePath) {
        new File(filePath).text.replace('$url', Globals.siteUrl)
    }

}