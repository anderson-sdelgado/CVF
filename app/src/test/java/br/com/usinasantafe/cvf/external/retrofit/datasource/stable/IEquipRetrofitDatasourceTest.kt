package br.com.usinasantafe.cvf.external.retrofit.datasource.stable

import br.com.usinasantafe.cvf.di.external.ApiModuleTest.provideRetrofitTest
import br.com.usinasantafe.cvf.external.retrofit.api.stable.EquipApi
import br.com.usinasantafe.cvf.infra.models.retrofit.stable.EquipRetrofitModel
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Test
import kotlin.test.assertEquals

class IEquipRetrofitDatasourceTest {

    @Test
    fun `listAll - Check return failure if token is invalid`() =
        runTest {
            val server = MockWebServer()
            server.start()
            server.enqueue(
                MockResponse().setBody(resultFailureAuthorization)
            )
            val retrofit = provideRetrofitTest(
                server.url("/").toString()
            )
            val service = retrofit.create(EquipApi::class.java)
            val datasource = IEquipRetrofitDatasource(service, service)
            val result = datasource.listAll("TOKEN")
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRetrofitDatasource.listAll",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception: Authorization header is missing",
                result.exceptionOrNull()!!.cause.toString()
            )
            server.shutdown()
        }

    @Test
    fun `listAll - Check return failure if have Error 404`() =
        runTest {
            val server = MockWebServer()
            server.start()
            server.enqueue(
                MockResponse().setResponseCode(404)
            )
            val retrofit = provideRetrofitTest(
                server.url("/").toString()
            )
            val service = retrofit.create(EquipApi::class.java)
            val datasource = IEquipRetrofitDatasource(service, service)
            val result = datasource.listAll("TOKEN")

            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRetrofitDatasource.listAll",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.NullPointerException",
                result.exceptionOrNull()!!.cause.toString()
            )
            server.shutdown()
        }

    @Test
    fun `listAll - Check return correct`() =
        runTest {
            val server = MockWebServer()
            server.start()
            server.enqueue(
                MockResponse().setBody(resultSuccessList)
            )
            val retrofit = provideRetrofitTest(
                server.url("").toString()
            )
            val service = retrofit.create(EquipApi::class.java)
            val datasource = IEquipRetrofitDatasource( service, service)
            val result = datasource.listAll("TOKEN")

            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                Result.success(
                    listOf(
                        EquipRetrofitModel(
                            id = 1,
                            nro = 1,
                            idOperClass = 1,
                            type = 1,
                            tag = ""
                        ),
                        EquipRetrofitModel(
                            id = 2,
                            nro = 2,
                            idOperClass = 2,
                            type = 1,
                            tag = ""
                        )
                    )
                ),
                result
            )
            server.shutdown()
        }

    @Test
    fun `checkByNroCart - Check return failure if token is invalid`() =
        runTest {
            val server = MockWebServer()
            server.start()
            server.enqueue(
                MockResponse().setBody(resultFailureAuthorization)
            )
            val retrofit = provideRetrofitTest(
                server.url("/").toString()
            )
            val service = retrofit.create(EquipApi::class.java)
            val datasource = IEquipRetrofitDatasource(service, service)
            val result = datasource.checkByNroCart("TOKEN", 1)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRetrofitDatasource.checkByNroCart",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception: Authorization header is missing",
                result.exceptionOrNull()!!.cause.toString()
            )
            server.shutdown()
        }

    @Test
    fun `checkByNroCart - Check return failure if have Error 404`() =
        runTest {
            val server = MockWebServer()
            server.start()
            server.enqueue(
                MockResponse().setResponseCode(404)
            )
            val retrofit = provideRetrofitTest(
                server.url("/").toString()
            )
            val service = retrofit.create(EquipApi::class.java)
            val datasource = IEquipRetrofitDatasource(service, service)
            val result = datasource.checkByNroCart("TOKEN", 1)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRetrofitDatasource.checkByNroCart",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.NullPointerException",
                result.exceptionOrNull()!!.cause.toString()
            )
            server.shutdown()
        }

    @Test
    fun `checkByNroCart - Check return correct`() =
        runTest {
            val server = MockWebServer()
            server.start()
            server.enqueue(
                MockResponse().setBody(resultSuccessCart)
            )
            val retrofit = provideRetrofitTest(
                server.url("/").toString()
            )
            val service = retrofit.create(EquipApi::class.java)
            val datasource = IEquipRetrofitDatasource(service, service)
            val result = datasource.checkByNroCart("TOKEN", 1)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                EquipRetrofitModel(
                    id = 1,
                    nro = 1,
                    idOperClass = 1,
                    type = 1,
                    tag = "",
                    idFront = 1,
                    cdFront = 1,
                    descriptionFront = "Front 1",
                    idRelease = 2,
                    nroOSRelease = 123456,
                    idPropAgrRelease = 10,
                    descPropAgrRelease = "Test",
                    dateHourExitMill = "19/10/2026 00:00",
                    dateHourArrivalField = "19/10/2026 01:00",
                    flagPreCEC = 1,
                    nroCEC = 123456,
                    dateHourCEC = "19/10/2026 02:00"
                ),
                result.getOrNull()!!
            )
            server.shutdown()
        }

    @Test
    fun `checkByNroTruckAndIdFront - Check return failure if token is invalid`() =
        runTest {
            val server = MockWebServer()
            server.start()
            server.enqueue(
                MockResponse().setBody(resultFailureAuthorization)
            )
            val retrofit = provideRetrofitTest(
                server.url("/").toString()
            )
            val service = retrofit.create(EquipApi::class.java)
            val datasource = IEquipRetrofitDatasource(service, service)
            val result = datasource.checkByNroTruckAndIdFront("TOKEN", 1, 1)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRetrofitDatasource.checkByNroTruckAndIdFront",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception: Authorization header is missing",
                result.exceptionOrNull()!!.cause.toString()
            )
            server.shutdown()
        }

    @Test
    fun `checkByNroTruckAndIdFront - Check return failure if have Error 404`() =
        runTest {
            val server = MockWebServer()
            server.start()
            server.enqueue(
                MockResponse().setResponseCode(404)
            )
            val retrofit = provideRetrofitTest(
                server.url("/").toString()
            )
            val service = retrofit.create(EquipApi::class.java)
            val datasource = IEquipRetrofitDatasource(service, service)
            val result = datasource.checkByNroTruckAndIdFront("TOKEN", 1, 1)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRetrofitDatasource.checkByNroTruckAndIdFront",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.NullPointerException",
                result.exceptionOrNull()!!.cause.toString()
            )
            server.shutdown()
        }

    @Test
    fun `checkByNroTruckAndIdFront - Check return correct`() =
        runTest {
            val server = MockWebServer()
            server.start()
            server.enqueue(
                MockResponse().setBody(resultSuccessTruck)
            )
            val retrofit = provideRetrofitTest(
                server.url("/").toString()
            )
            val service = retrofit.create(EquipApi::class.java)
            val datasource = IEquipRetrofitDatasource(service, service)
            val result = datasource.checkByNroCart("TOKEN", 1)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                EquipRetrofitModel(
                    id = 1,
                    nro = 1,
                    idOperClass = 1,
                    type = 1,
                    tag = "",
                    idFront = 1,
                    cdFront = 1,
                    descriptionFront = "Front 1",
                    idRelease = 2,
                    nroOSRelease = 123456,
                    idPropAgrRelease = 10,
                    descPropAgrRelease = "Test",
                    dateHourExitMill = "19/10/2026 00:00",
                    dateHourArrivalField = "19/10/2026 01:00",
                    flagPreCEC = 1,
                ),
                result.getOrNull()!!
            )
            server.shutdown()
        }

    private val resultFailureAuthorization = """
        {
            "status": "error",
            "failure": "Authorization header is missing"
        }
    """.trimIndent()

    private val resultSuccessList = """
        {
            "status": "success",
            "data": 
                [
                  {"id":1,"nro":1,"idOperClass":1,"type":1,"tag":""},
                  {"id":2,"nro":2,"idOperClass":2,"type":1,"tag":""}
                ]
        }
    """.trimIndent()

    private val resultSuccessCart = """
        {
            "status": "success",
            "data": {"id":1,"nro":1,"idOperClass":1,"type":1,"tag":"","idFront":1,"cdFront":1,"descriptionFront":"Front 1","idRelease":2,"nroOSRelease":123456,"idPropAgrRelease":10,"descPropAgrRelease":"Test","dateHourExitMill":"19/10/2026 00:00","dateHourArrivalField":"19/10/2026 01:00","flagPreCEC":1,"nroCEC":123456,"dateHourCEC":"19/10/2026 02:00"}
        }
    """.trimIndent()

    private val resultSuccessTruck = """
        {
            "status": "success",
            "data": {"id":1,"nro":1,"idOperClass":1,"type":1,"tag":"","idFront":1,"cdFront":1,"descriptionFront":"Front 1","idRelease":2,"nroOSRelease":123456,"idPropAgrRelease":10,"descPropAgrRelease":"Test","dateHourExitMill":"19/10/2026 00:00","dateHourArrivalField":"19/10/2026 01:00","flagPreCEC":1}
        }
    """.trimIndent()

}