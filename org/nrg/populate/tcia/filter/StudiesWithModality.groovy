package org.nrg.populate.tcia.filter

import org.nrg.populate.tcia.TciaProcessor
import org.nrg.populate.tcia.TciaStudy

class StudiesWithModality extends TciaStudyFilter {

    List<String> modalities = []

    StudiesWithModality() {
        super(true)
    }

    @Override
    void filter(List<TciaStudy> filterables) {
        filterables.removeIf { study ->
            !study.series.any { it.modality in modalities }
        }
    }

    @Override
    void partialFilter(TciaProcessor tciaProcessor, List<TciaStudy> studies) {
        // we can filter out patients with no studies of any of the modalities
        studies.collection.unique(false).each { collection ->
            final List<String> allowedPatientIDs = modalities.collect { modality ->
                tciaProcessor.queryEndpoint('PatientsByModality', ['format' : 'json', 'Modality' : modality, 'Collection' : collection]).then().assertThat().statusCode(200).and().extract().response().jsonPath().getList('PatientID')
            }.flatten().unique(false) as List<String>

            studies.removeIf { study ->
                study.collection == collection && !(study.patientID in allowedPatientIDs)
            }
        }
    }

}
