package org.nrg.populate.tcia

import org.nrg.xnat.interfaces.XnatInterface

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

class TciaMetadataCache {

    private static final Path BASE_PATH = Paths.get('data', 'TCIA_LOCAL_METADATA_CACHE')

    static {
        Files.createDirectories(BASE_PATH)
    }

    private static Path makeCollectionPath(String collection) {
        BASE_PATH.resolve(collection)
    }

    private static Path makeStudiesPath(String collection, String patientID) {
        makeCollectionPath(collection).resolve(patientID + '_studies.json')
    }

    static boolean studiesAlreadyCachedFor(String collection, String patientID) {
        makeStudiesPath(collection, patientID).toFile().exists()
    }

    static List<TciaStudy> readStudiesFromCache(String collection, String patientID) {
        XnatInterface.XNAT_REST_MAPPER.readValue(
                makeStudiesPath(collection, patientID).toFile(),
                TciaStudy[]
        )
    }

    static void cacheStudies(List<TciaStudy> studies) {
        final String collection = studies[0].collection
        Files.createDirectories(makeCollectionPath(collection))
        XnatInterface.XNAT_REST_MAPPER.writeValue(makeStudiesPath(collection, studies[0].patientID).toFile(), studies)
    }

}
