package org.nrg.populate.tcia.filter.study

import org.nrg.populate.tcia.TciaStudy

class PatientIDFilter extends TciaSeriesIndependentStudyFilter {

    List<String> allowedPatients = []

    @Override
    void filter(List<TciaStudy> studies) {
        studies.removeIf { study ->
            !(study.patientID in allowedPatients)
        }
    }

}
