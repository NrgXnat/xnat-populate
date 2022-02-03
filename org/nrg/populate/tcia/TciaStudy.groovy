package org.nrg.populate.tcia

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.databind.PropertyNamingStrategy
import com.fasterxml.jackson.databind.annotation.JsonNaming
import org.apache.commons.codec.digest.DigestUtils
import org.nrg.testing.CommonStringUtils

@JsonNaming(PropertyNamingStrategy.UpperCamelCaseStrategy)
class TciaStudy implements TciaFilterable {

    String collection
    String patientID
    String patientName
    String patientSex
    String studyInstanceUID
    String studyDate
    String studyDescription
    String patientAge
    int seriesCount
    @JsonIgnore List<TciaSeries> series = []

    String resolveName(String templateString) {
        CommonStringUtils.replaceRecursively(templateString, [
                (TciaTemplates.PATIENT_NAME) : patientName,
                (TciaTemplates.PATIENT_ID) : patientID,
                (TciaTemplates.HASH_STUDY_INSTANCE_UID) : new BigInteger(1, DigestUtils.md5(studyInstanceUID)).toString(Character.MAX_RADIX),
                (TciaTemplates.STUDY_DATE) : studyDate ?: ''
        ])
    }

}
