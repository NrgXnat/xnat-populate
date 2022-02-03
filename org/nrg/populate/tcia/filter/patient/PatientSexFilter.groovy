package org.nrg.populate.tcia.filter.patient

import org.nrg.populate.tcia.TciaPatient

class PatientSexFilter extends TciaPatientFilter {

    String includedSex

    @Override
    void filter(List<TciaPatient> patients) {
        patients.removeIf { patient ->
            patient.patientSex != includedSex
        }
    }

}
