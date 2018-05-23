package org.nrg.populate.tcia.filter

import org.nrg.populate.tcia.TciaProcessor
import org.nrg.populate.tcia.TciaStudy

class PatientSexFilter extends TciaStudyFilter {

    String includedSex

    PatientSexFilter() {
        super(false)
    }

    @Override
    void partialFilter(TciaProcessor tciaProcessor, List<TciaStudy> studies) {
        throw new RuntimeException('Not supported.')
    }

    @Override
    void filter(List<TciaStudy> studies) {
        studies.removeIf { study ->
            study.patientSex != includedSex
        }
    }

}
