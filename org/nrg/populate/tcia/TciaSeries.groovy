package org.nrg.populate.tcia

import com.fasterxml.jackson.databind.PropertyNamingStrategy
import com.fasterxml.jackson.databind.annotation.JsonNaming

@JsonNaming(PropertyNamingStrategy.UpperCamelCaseStrategy)
class TciaSeries implements TciaFilterable {

    String seriesInstanceUID
    String studyInstanceUID
    String modality
    String protocolName
    String seriesDate
    String seriesDescription
    String bodyPartExamined
    String seriesNumber // badly formatted from TCIA
    String collection
    String manufacturer
    String manufacturerModelName
    String softwareVersions
    String visibility
    int imageCount
    String annotationsFlag

}
