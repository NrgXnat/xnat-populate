package org.nrg.populate.tcia

import com.jayway.restassured.RestAssured
import com.jayway.restassured.response.Response
import org.nrg.populate.util.Globals
import org.nrg.testing.HttpUtils

import java.nio.file.Files
import java.nio.file.Path

@SuppressWarnings('GrMethodMayBeStatic')
class TciaApiClient {

    List<String> readCollectionNames() {
        queryEndpoint('getCollectionValues', ['format' : 'json']).then().assertThat().statusCode(200).and().extract().jsonPath().getList('Collection')
    }

    List<TciaStudy> readStudiesInCollection(String collection) {
        queryEndpoint('getPatientStudy', ['format' : 'json', 'Collection' : collection]).then().assertThat().statusCode(200).and().extract().response().as(TciaStudy[])
    }

    List<TciaSeries> readSeriesInCollection(String collection) {
        readSeriesMatchingCriteria(['Collection' : collection])
    }

    List<TciaSeries> readSeriesInStudy(String studyInstanceUID) {
        readSeriesMatchingCriteria(['StudyInstanceUID' : studyInstanceUID])
    }

    File downloadSeriesToFile(String seriesInstanceUID, File target = null) {
        println("Pulling series ${seriesInstanceUID} from TCIA...")
        final File zip = target ?: Files.createTempFile(seriesInstanceUID, '.zip').toFile()
        final Response response = queryEndpoint('getImage', ['SeriesInstanceUID' : seriesInstanceUID])
        HttpUtils.saveBinaryResponseToFile(response, zip)
        zip
    }

    File downloadStudyToFile(String studyInstanceUID, List<String> seriesInstanceUIDs = null, File target = null) {
        final File sessionZip = target ?: Files.createTempFile(studyInstanceUID, '.zip').toFile()
        final Path tempStudyDir = Files.createTempDirectory(studyInstanceUID)
        (seriesInstanceUIDs ?: readSeriesInStudy(studyInstanceUID)*.seriesInstanceUID).each { seriesInstanceUID ->
            final Path zip = Files.createTempFile(tempStudyDir, seriesInstanceUID, '.zip')
            downloadSeriesToFile(seriesInstanceUID, zip.toFile())
        }
        Globals.antBuilder.zip(basedir: tempStudyDir.toFile(), destfile: sessionZip)
        sessionZip
    }

    List<TciaSeries> readSeriesMatchingCriteria(Map<String, String> criteria) {
        criteria.put('format', 'json')
        queryEndpoint('getSeries', criteria).then().assertThat().statusCode(200).and().extract().response().as(TciaSeries[])
    }

    Response queryEndpoint(String endpoint, Map<String, ?> queryParams) {
        RestAssured.given().queryParams(queryParams).get("https://services.cancerimagingarchive.net/services/v3/TCIA/query/${endpoint}")
    }

}
