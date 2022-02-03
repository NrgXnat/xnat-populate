package org.nrg.populate.tcia

class TciaStudyRequest {

    String studyInstanceUID
    List<String> seriesInstanceUIDs = []
    LocalDicomMod localDicomMod

}
