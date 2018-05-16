package org.nrg.populate.tcia

import com.fasterxml.jackson.annotation.JsonProperty

class TciaStudy implements TciaFilterable {

    @JsonProperty('Collection') String collection
    @JsonProperty('PatientID') String patientID
    @JsonProperty('PatientName') String patientName
    @JsonProperty('PatientSex') String patientSex
    @JsonProperty('StudyInstanceUID') String studyInstanceUID
    @JsonProperty('StudyDate') String studyDate
    @JsonProperty('StudyDescription') String studyDescription
    @JsonProperty('PatientAge') String patientAge
    @JsonProperty('SeriesCount') int seriesCount
    List<TciaSeries> series = []

}
