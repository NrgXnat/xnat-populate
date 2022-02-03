package org.nrg.populate.tcia.filter.patient

import org.nrg.populate.tcia.TciaPatient

class PatientIDFilter extends TciaPatientFilter {

    List<String> allowedPatients = []
    boolean regex = false

    @Override
    void filter(List<TciaPatient> patients) {
        patients.removeIf { patient ->
            regex ? !allowedPatients.any { patient.patientID.matches(it) } : !(patient.patientID in allowedPatients)
        }
    }

}
