package org.nrg.populate.tcia.filter.study

import org.nrg.populate.tcia.TciaStudy

class MinimumStudyCountFilter extends TciaSeriesIndependentStudyFilter {

    int numStudies

    @Override
    void filter(List<TciaStudy> studies) {
        studies.removeIf { study ->
            studies.findAll { it.patientID == study.patientID }.size() < numStudies
        }
    }

}
