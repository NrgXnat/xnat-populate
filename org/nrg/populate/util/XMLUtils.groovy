package org.nrg.populate.util

import org.apache.commons.lang.StringUtils

public class XMLUtils {

    private static String siteUrl

    static void setUrl(String url) {
        siteUrl = StringUtils.stripEnd(url, "/")
    }

    static String readXML(String filePath) {
        new File(filePath).text.replace('$url', siteUrl)
    }
}