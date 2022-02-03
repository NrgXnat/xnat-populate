package org.nrg.populate.tcia

import com.fasterxml.jackson.databind.PropertyNamingStrategy
import com.fasterxml.jackson.databind.annotation.JsonNaming
import org.nrg.testing.CommonStringUtils

@JsonNaming(PropertyNamingStrategy.UpperCamelCaseStrategy)
class TciaPatient implements TciaFilterable {

    String patientID
    String patientName
    String patientSex
    String collection
    List<TciaStudy> studies = []

    String resolveName(String templateString) {
        CommonStringUtils.replaceRecursively(templateString, [
                (TciaTemplates.PATIENT_NAME) : patientName,
                (TciaTemplates.PATIENT_ID) : patientID
        ])
    }

}