package br.com.usinasantafe.cvf.infra.repositories.stable

import br.com.usinasantafe.cvf.domain.entities.stable.Equip
import br.com.usinasantafe.cvf.infra.datasource.retrofit.stable.EquipRetrofitDatasource
import br.com.usinasantafe.cvf.infra.datasource.room.stable.EquipRoomDatasource
import br.com.usinasantafe.cvf.infra.models.retrofit.stable.EquipRetrofitModel
import br.com.usinasantafe.cvf.infra.models.room.stable.EquipRoomModel
import br.com.usinasantafe.cvf.lib.TypeEquip
import br.com.usinasantafe.cvf.utils.resultFailure
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.atLeastOnce
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals

class IEquipRepositoryTest {

    private val equipRoomDatasource = mock<EquipRoomDatasource>()
    private val equipRetrofitDatasource = mock<EquipRetrofitDatasource>()
    private val repository = IEquipRepository(
        equipRetrofitDatasource = equipRetrofitDatasource,
        equipRoomDatasource = equipRoomDatasource
    )

    @Test
    fun `addAll - Check return failure if have error`() =
        runTest {
            val roomModelList = listOf(
                EquipRoomModel(
                    id = 1,
                    nro = 1,
                    idOperClass = 1,
                    type = TypeEquip.CART,
                    tag = ""
                )
            )
            val entityList = listOf(
                Equip(
                    id = 1,
                    nro = 1,
                    idOperClass = 1,
                    type = TypeEquip.CART,
                    tag = ""
                )
            )
            whenever(
                equipRoomDatasource.addAll(roomModelList)
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.addAll",
                    "-",
                    Exception()
                )
            )
            val result = repository.addAll(entityList)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.addAll -> IEquipRoomDatasource.addAll",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `addAll - Check return true if function execute successfully`() =
        runTest {
            val roomModelList = listOf(
                EquipRoomModel(
                    id = 1,
                    nro = 1,
                    idOperClass = 1,
                    type = TypeEquip.CART,
                    tag = ""
                )
            )
            val entityList = listOf(
                Equip(
                    id = 1,
                    nro = 1,
                    idOperClass = 1,
                    type = TypeEquip.CART,
                    tag = ""
                )
            )
            val result = repository.addAll(entityList)
            verify(equipRoomDatasource, atLeastOnce()).addAll(roomModelList)
            assertEquals(
                true,
                result.isSuccess
            )
        }

    @Test
    fun `deleteAll - Check return failure if have error`() =
        runTest {
            whenever(
                equipRoomDatasource.deleteAll()
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.deleteAll",
                    "-",
                    Exception()
                )
            )
            val result = repository.deleteAll()
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.deleteAll -> IEquipRoomDatasource.deleteAll",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `deleteAll - Check return true if function execute successfully`() =
        runTest {
            val result = repository.deleteAll()
            verify(equipRoomDatasource, atLeastOnce()).deleteAll()
            assertEquals(
                true,
                result.isSuccess
            )
        }

    @Test
    fun `listAll - Check return failure if have error`() =
        runTest {
            whenever(
                equipRetrofitDatasource.listAll("token")
            ).thenReturn(
                resultFailure(
                    "IEquipRetrofitDatasource.listAll",
                    "-",
                    Exception()
                )
            )
            val result = repository.listAll("token")
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.listAll -> IEquipRetrofitDatasource.listAll",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `listAll - Check return true if function execute successfully`() =
        runTest {
            val retrofitModelList = listOf(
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
            val entityList = listOf(
                Equip(
                    id = 1,
                    nro = 1,
                    idOperClass = 1,
                    type = TypeEquip.TRUCK,
                    tag = ""
                ),
                Equip(
                    id = 2,
                    nro = 2,
                    idOperClass = 2,
                    type = TypeEquip.TRUCK,
                    tag = ""
                )
            )
            whenever(
                equipRetrofitDatasource.listAll("token")
            ).thenReturn(
                Result.success(
                    retrofitModelList
                )
            )
            val result = repository.listAll("token")
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                entityList,
                result.getOrNull()!!
            )
        }

    @Test
    fun `checkByNroCart(Retrofit) - Check return failure if have error in EquipRetrofitDatasource checkByNroCart`() =
        runTest {
            whenever(
                equipRetrofitDatasource.checkByNroCart("token", 123456)
            ).thenReturn(
                resultFailure(
                    "IEquipRetrofitDatasource.checkByNroCart",
                    "-",
                    Exception()
                )
            )
            val result = repository.checkByNroCart("token", 123456)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.checkByNroCart -> IEquipRetrofitDatasource.checkByNroCart",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `checkByNroCart(Retrofit) - Check return failure if have error in EquipRoomDatasource deleteByReg`() =
        runTest {
            whenever(
                equipRetrofitDatasource.checkByNroCart("token", 123456)
            ).thenReturn(
                Result.success(
                    EquipRetrofitModel(
                        id = 0,
                        nro = 0,
                        idOperClass = 0,
                        type = 0,
                        tag = ""
                    )
                )
            )
            whenever(
                equipRoomDatasource.deleteByNro(123456)
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.deleteByNro",
                    "-",
                    Exception()
                )
            )
            val result = repository.checkByNroCart("token", 123456)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.checkByNroCart -> IEquipRoomDatasource.deleteByNro",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `checkByNroCart(Retrofit) - Check return id is 0 if function execute successfully and non-existent nro in web service`() =
        runTest {
            whenever(
                equipRetrofitDatasource.checkByNroCart("token", 123456)
            ).thenReturn(
                Result.success(
                    EquipRetrofitModel(
                        id = 0,
                        nro = 0,
                        idOperClass = 0,
                        type = 1,
                        tag = ""
                    )
                )
            )
            val result = repository.checkByNroCart("token", 123456)
            verify(equipRoomDatasource, atLeastOnce()).deleteByNro(123456)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                Equip(
                    id = 0,
                    nro = 0,
                    idOperClass = 0,
                    type = TypeEquip.TRUCK,
                    tag = ""
                ),
                result.getOrNull()!!
            )
        }

    @Test
    fun `checkByNroCart(Retrofit) - Check return failure if have error in ColabRoomDatasource add`() =
        runTest {
            whenever(
                equipRetrofitDatasource.checkByNroCart("token", 123)
            ).thenReturn(
                Result.success(
                    EquipRetrofitModel(
                        id = 12,
                        nro = 123,
                        idOperClass = 10,
                        type = 1,
                        tag = ""
                    )
                )
            )
            whenever(
                equipRoomDatasource.add(
                    EquipRoomModel(
                        id = 12,
                        nro = 123,
                        idOperClass = 10,
                        type = TypeEquip.TRUCK,
                        tag = ""
                    )
                )
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.add",
                    "-",
                    Exception()
                )
            )
            val result = repository.checkByNroCart("token", 123)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.checkByNroCart -> IEquipRoomDatasource.add",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `checkByNroCart(Retrofit) - Check return entity if process execute successfully`() =
        runTest {
            whenever(
                equipRetrofitDatasource.checkByNroCart("token", 123)
            ).thenReturn(
                Result.success(
                    EquipRetrofitModel(
                        id = 12,
                        nro = 123,
                        idOperClass = 10,
                        type = 1,
                        tag = ""
                    )
                )
            )
            val result = repository.checkByNroCart("token", 123)
            verify(
                equipRoomDatasource,
                atLeastOnce()
            ).add(
                EquipRoomModel(
                    id = 12,
                    nro = 123,
                    idOperClass = 10,
                    type = TypeEquip.TRUCK,
                    tag = ""
                )
            )
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                Equip(
                    id = 12,
                    nro = 123,
                    idOperClass = 10,
                    type = TypeEquip.TRUCK,
                    tag = ""
                ),
                result.getOrNull()!!
            )
        }

    @Test
    fun `checkByNroTruckAndIdFront(Retrofit) - Check return failure if have error in EquipRetrofitDatasource checkByNroTruckAndIdFront`() =
        runTest {
            whenever(
                equipRetrofitDatasource.checkByNroTruckAndIdFront("token", 123, 1)
            ).thenReturn(
                resultFailure(
                    "IEquipRetrofitDatasource.checkByNroTruckAndIdFront",
                    "-",
                    Exception()
                )
            )
            val result = repository.checkByNroTruckAndIdFront("token", 123, 1)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.checkByNroTruckAndIdFront -> IEquipRetrofitDatasource.checkByNroTruckAndIdFront",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `checkByNroTruckAndIdFront(Retrofit) - Check return failure if have error in EquipRoomDatasource deleteByNro`() =
        runTest {
            whenever(
                equipRetrofitDatasource.checkByNroTruckAndIdFront("token", 123, 1)
            ).thenReturn(
                Result.success(
                    EquipRetrofitModel(
                        id = 0,
                        nro = 0,
                        idOperClass = 0,
                        type = 1,
                        tag = ""
                    )
                )
            )
            whenever(
                equipRoomDatasource.deleteByNro(123)
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.deleteByNro",
                    "-",
                    Exception()
                )
            )
            val result = repository.checkByNroTruckAndIdFront("token", 123, 1)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.checkByNroTruckAndIdFront -> IEquipRoomDatasource.deleteByNro",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `checkByNroTruckAndIdFront(Retrofit) - Check return id is 0 if function execute successfully and non-existent nro in web service`() =
        runTest {
            whenever(
                equipRetrofitDatasource.checkByNroTruckAndIdFront("token", 123, 1)
            ).thenReturn(
                Result.success(
                    EquipRetrofitModel(
                        id = 0,
                        nro = 0,
                        idOperClass = 0,
                        type = 1,
                        tag = ""
                    )
                )
            )
            val result = repository.checkByNroTruckAndIdFront("token", 123, 1)
            verify(equipRoomDatasource, atLeastOnce()).deleteByNro(123)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                Equip(
                    id = 0,
                    nro = 0,
                    idOperClass = 0,
                    type = TypeEquip.TRUCK,
                    tag = ""
                ),
                result.getOrNull()!!
            )
        }

    @Test
    fun `checkByNroTruckAndIdFront(Retrofit) - Check return failure if have error in EquipRoomDatasource add`() =
        runTest {
            whenever(
                equipRetrofitDatasource.checkByNroTruckAndIdFront("token", 123, 1)
            ).thenReturn(
                Result.success(
                    EquipRetrofitModel(
                        id = 1,
                        nro = 200,
                        idOperClass = 10,
                        type = 1,
                        tag = ""
                    )
                )
            )
            whenever(
                equipRoomDatasource.add(
                    EquipRoomModel(
                        id = 1,
                        nro = 200,
                        idOperClass = 10,
                        type = TypeEquip.TRUCK,
                        tag = ""
                    )
                )
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.add",
                    "-",
                    Exception()
                )
            )
            val result = repository.checkByNroTruckAndIdFront("token", 123, 1)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.checkByNroTruckAndIdFront -> IEquipRoomDatasource.add",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `checkByNroTruckAndIdFront(Retrofit) - Check return correct if function execute successfully`() =
        runTest {
            whenever(
                equipRetrofitDatasource.checkByNroTruckAndIdFront("token", 123, 1)
            ).thenReturn(
                Result.success(
                    EquipRetrofitModel(
                        id = 1,
                        nro = 200,
                        idOperClass = 10,
                        type = 1,
                        tag = ""
                    )
                )
            )
            val result = repository.checkByNroTruckAndIdFront("token", 123, 1)
            verify(equipRoomDatasource, atLeastOnce()).add(
                EquipRoomModel(
                    id = 1,
                    nro = 200,
                    idOperClass = 10,
                    type = TypeEquip.TRUCK,
                    tag = ""
                )
            )
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                Equip(
                    id = 1,
                    nro = 200,
                    idOperClass = 10,
                    type = TypeEquip.TRUCK,
                    tag = ""
                ),
                result.getOrNull()!!
            )
        }

    @Test
    fun `checkByNroCart(Room) - Check return failure if have error in EquipRoomDatasource hasByNro`() =
        runTest {
            whenever(
                equipRoomDatasource.hasByNro(2500)
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.hasByNro",
                    "-",
                    Exception()
                )
            )
            val result = repository.checkByNroCart(2500)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.checkByNroCart -> IEquipRoomDatasource.hasByNro",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `checkByNroCart(Room) - Check return false if EquipRoomDatasource hasByNro return false`() =
        runTest {
            whenever(
                equipRoomDatasource.hasByNro(2250)
            ).thenReturn(
                Result.success(false)
            )
            val result = repository.checkByNroCart(2250)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                false,
                result.getOrNull()!!
            )
        }

    @Test
    fun `checkByNroCart(Room) - Check return failure if have error in EquipRoomDatasource getTypeByNro`() =
        runTest {
            whenever(
                equipRoomDatasource.hasByNro(2250)
            ).thenReturn(
                Result.success(true)
            )
            whenever(
                equipRoomDatasource.getTypeByNro(2250)
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.getTypeByNro",
                    "-",
                    Exception()
                )
            )
            val result = repository.checkByNroCart(2250)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.checkByNroCart -> IEquipRoomDatasource.getTypeByNro",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `checkByNroCart(Room) - Check return false if function execute successfully and type is truck`() =
        runTest {
            whenever(
                equipRoomDatasource.hasByNro(2550)
            ).thenReturn(
                Result.success(true)
            )
            whenever(
                equipRoomDatasource.getTypeByNro(2550)
            ).thenReturn(
                Result.success(TypeEquip.TRUCK)
            )
            val result = repository.checkByNroCart(2550)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                false,
                result.getOrNull()!!
            )
        }

    @Test
    fun `checkByNroCart(Room) - Check return true if function execute successfully and type is cart`() =
        runTest {
            whenever(
                equipRoomDatasource.hasByNro(2550)
            ).thenReturn(
                Result.success(true)
            )
            whenever(
                equipRoomDatasource.getTypeByNro(2550)
            ).thenReturn(
                Result.success(TypeEquip.CART)
            )
            val result = repository.checkByNroCart(2550)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                true,
                result.getOrNull()!!
            )
        }

    @Test
    fun `checkByNroTruck(Room) - Check return failure if have error in EquipRoomDatasource hasByNro`() =
        runTest {
            whenever(
                equipRoomDatasource.hasByNro(2500)
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.hasByNro",
                    "-",
                    Exception()
                )
            )
            val result = repository.checkByNroTruck(2500)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.checkByNroTruck -> IEquipRoomDatasource.hasByNro",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `checkByNroTruck(Room) - Check return false if EquipRoomDatasource hasByNro return false`() =
        runTest {
            whenever(
                equipRoomDatasource.hasByNro(2250)
            ).thenReturn(
                Result.success(false)
            )
            val result = repository.checkByNroTruck(2250)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                false,
                result.getOrNull()!!
            )
        }

    @Test
    fun `checkByNroTruck(Room) - Check return failure if have error in EquipRoomDatasource getTypeByNro`() =
        runTest {
            whenever(
                equipRoomDatasource.hasByNro(2500)
            ).thenReturn(
                Result.success(true)
            )
            whenever(
                equipRoomDatasource.getTypeByNro(2500)
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.getTypeByNro",
                    "-",
                    Exception()
                )
            )
            val result = repository.checkByNroTruck(2500)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.checkByNroTruck -> IEquipRoomDatasource.getTypeByNro",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `getById - Check return failure if have error in EquipRoomDatasource getById`() =
        runTest {
            whenever(
                equipRoomDatasource.getById(10)
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.getById",
                    "-",
                    Exception()
                )
            )
            val result = repository.getById(10)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.getById -> IEquipRoomDatasource.getById",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `checkByNroTruck(Room) - Check return true if function execute successfully and type is truck`() =
        runTest {
            whenever(
                equipRoomDatasource.hasByNro(2550)
            ).thenReturn(
                Result.success(true)
            )
            whenever(
                equipRoomDatasource.getTypeByNro(2550)
            ).thenReturn(
                Result.success(TypeEquip.TRUCK)
            )
            val result = repository.checkByNroTruck(2550)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                true,
                result.getOrNull()!!
            )
        }

    @Test
    fun `checkByNroTruck(Room) - Check return false if function execute successfully and type is cart`() =
        runTest {
            whenever(
                equipRoomDatasource.hasByNro(2550)
            ).thenReturn(
                Result.success(true)
            )
            whenever(
                equipRoomDatasource.getTypeByNro(2550)
            ).thenReturn(
                Result.success(TypeEquip.CART)
            )
            val result = repository.checkByNroTruck(2550)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                false,
                result.getOrNull()!!
            )
        }

    @Test
    fun `getById - Check return correct if function execute successfully`() =
        runTest {
            whenever(
                equipRoomDatasource.getById(10)
            ).thenReturn(
                Result.success(
                    EquipRoomModel(
                        id = 10,
                        nro = 10,
                        idOperClass = 10,
                        type = TypeEquip.TRUCK,
                        tag = ""
                    )
                )
            )
            val result = repository.getById(10)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                Equip(
                    id = 10,
                    nro = 10,
                    idOperClass = 10,
                    type = TypeEquip.TRUCK,
                    tag = ""
                ),
                result.getOrNull()!!
            )
        }

    @Test
    fun `getIdByNro - Check return failure if have error in EquipRoomDatasource getIdByNro`() =
        runTest {
            whenever(
                equipRoomDatasource.getIdByNro(200)
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.getIdByNro",
                    "-",
                    Exception()
                )
            )
            val result = repository.getIdByNro(200)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.getIdByNro -> IEquipRoomDatasource.getIdByNro",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `getIdByNro - Check return correct if function execute successfully`() =
        runTest {
            whenever(
                equipRoomDatasource.getIdByNro(200)
            ).thenReturn(
                Result.success(10)
            )
            val result = repository.getIdByNro(200)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                10,
                result.getOrNull()!!
            )
        }

    @Test
    fun `getCdClassOperByNro - Check return failure if have error in EquipRoomDatasource getCdClassOperByNro`() =
        runTest {
            whenever(
                equipRoomDatasource.getCdClassOperByNro(100)
            ).thenReturn(
                resultFailure(
                    "IEquipRoomDatasource.getCdClassOperByNro",
                    "-",
                    Exception()
                )
            )
            val result = repository.getCdClassOperByNro(100)
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "IEquipRepository.getCdClassOperByNro -> IEquipRoomDatasource.getCdClassOperByNro",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `getCdClassOperByNro - Check return correct if function execute successfully`() =
        runTest {
            whenever(
                equipRoomDatasource.getCdClassOperByNro(100)
            ).thenReturn(
                Result.success(5)
            )
            val result = repository.getCdClassOperByNro(100)
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                5,
                result.getOrNull()!!
            )
        }

}
