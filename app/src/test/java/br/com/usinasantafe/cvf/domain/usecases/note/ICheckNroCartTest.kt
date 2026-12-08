package br.com.usinasantafe.cvf.domain.usecases.note

import br.com.usinasantafe.cvf.domain.entities.stable.Equip
import br.com.usinasantafe.cvf.domain.repositories.stable.EquipRepository
import br.com.usinasantafe.cvf.domain.usecases.common.Token
import br.com.usinasantafe.cvf.lib.CheckCart
import br.com.usinasantafe.cvf.lib.TypeEquip
import br.com.usinasantafe.cvf.presenter.model.CECModel
import br.com.usinasantafe.cvf.utils.CheckNetwork
import br.com.usinasantafe.cvf.utils.resultFailure
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever
import java.net.SocketTimeoutException
import java.util.Date
import kotlin.test.assertEquals

class ICheckNroCartTest {

    private val token = mock<Token>()
    private val checkNetwork = mock<CheckNetwork>()
    private val equipRepository = mock<EquipRepository>()
    private val usecase = ICheckNroCart(
        token = token,
        checkNetwork = checkNetwork,
        equipRepository = equipRepository
    )

    @Test
    fun `Check return failure if value of field is incorrect`() =
        runTest {
            val result = usecase("de25")
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "ICheckNroCart -> stringToInt",
                result.exceptionOrNull()!!.message,
            )
            assertEquals(
                "java.lang.NumberFormatException: For input string: \"de25\"",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `Check return failure if have error in EquipRepository check`() =
        runTest {
            whenever(
                checkNetwork.isConnected()
            ).thenReturn(
                false
            )
            whenever(
                equipRepository.checkByNroCart(100)
            ).thenReturn(
                resultFailure(
                    "IEquipRepository.checkNroCart",
                    "-",
                    Exception()
                )
            )
            val result = usecase("100")
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "ICheckNroCart -> IEquipRepository.checkNroCart",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `Check return correct if no connection and function execute successfully`() =
        runTest {
            whenever(
                checkNetwork.isConnected()
            ).thenReturn(
                false
            )
            whenever(
                equipRepository.checkByNroCart(100)
            ).thenReturn(
                Result.success(false)
            )
            val result = usecase("100")
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                Pair(CheckCart.INVALID, null),
                result.getOrNull()!!
            )
        }

    @Test
    fun `Check return failure if have connection and have error in token`() =
        runTest {
            whenever(
                checkNetwork.isConnected()
            ).thenReturn(
                true
            )
            whenever(
                token()
            ).thenReturn(
                resultFailure(
                    "IToken",
                    "-",
                    Exception()
                )
            )
            val result = usecase("100")
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "ICheckNroCart -> IToken",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `Check return failure if connection and have error in EquipRepository check(Retrofit)`() =
        runTest {
            whenever(
                checkNetwork.isConnected()
            ).thenReturn(
                true
            )
            whenever(
                token()
            ).thenReturn(
                Result.success("token")
            )
            whenever(
                equipRepository.checkByNroCart("token", 100)
            ).thenReturn(
                resultFailure(
                    "IEquipRepository.check(Retrofit)",
                    "-",
                    Exception()
                )
            )
            val result = usecase("100")
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "ICheckNroCart -> IEquipRepository.check(Retrofit)",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `Check return failure if connection and have connection error in EquipRepository check(Retrofit) and have error in EquipRepository check(Room)`() =
        runTest {
            whenever(
                checkNetwork.isConnected()
            ).thenReturn(
                true
            )
            whenever(
                token()
            ).thenReturn(
                Result.success("token")
            )
            whenever(
                equipRepository.checkByNroCart("token", 100)
            ).thenReturn(
                resultFailure(
                    "IEquipRepository.check(Retrofit)",
                    "-",
                    SocketTimeoutException()
                )
            )
            whenever(
                equipRepository.checkByNroCart(100)
            ).thenReturn(
                resultFailure(
                    "IEquipRepository.check(Room)",
                    "-",
                    Exception()
                )
            )
            val result = usecase("100")
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "ICheckNroCart -> IEquipRepository.check(Room)",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.Exception",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `Check return correct if connection and have connection error in ColabRepository check(Retrofit) and ColabRepository check(Room) execute successfully`() =
        runTest {
            whenever(
                checkNetwork.isConnected()
            ).thenReturn(
                true
            )
            whenever(
                token()
            ).thenReturn(
                Result.success("token")
            )
            whenever(
                equipRepository.checkByNroCart("token", 100)
            ).thenReturn(
                resultFailure(
                    "IEquipRepository.check(Retrofit)",
                    "-",
                    SocketTimeoutException()
                )
            )
            whenever(
                equipRepository.checkByNroCart(100)
            ).thenReturn(
                Result.success(false)
            )
            val result = usecase("100")
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(

                Pair(CheckCart.INVALID, null),
                result.getOrNull()!!
            )
        }

    @Test
    fun `Check return CheckCart INVALID if entity return id is 0`() =
        runTest {
            whenever(
                checkNetwork.isConnected()
            ).thenReturn(
                true
            )
            whenever(
                token()
            ).thenReturn(
                Result.success("token")
            )
            whenever(
                equipRepository.checkByNroCart("token", 100)
            ).thenReturn(
                Result.success(
                    Equip(
                        id = 0,
                        nro = 0,
                        idOperClass = 0,
                        type = TypeEquip.CART,
                        tag = ""
                    )
                )
            )
            val result = usecase("100")
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                Pair(CheckCart.INVALID, null),
                result.getOrNull()!!
            )
        }

    @Test
    fun `Check return failure if flagPreCEC is null`() =
        runTest {
            whenever(
                checkNetwork.isConnected()
            ).thenReturn(
                true
            )
            whenever(
                token()
            ).thenReturn(
                Result.success("token")
            )
            whenever(
                equipRepository.checkByNroCart("token", 100)
            ).thenReturn(
                Result.success(
                    Equip(
                        id = 1,
                        nro = 100,
                        idOperClass = 1,
                        type = TypeEquip.CART,
                        tag = ""
                    )
                )
            )
            val result = usecase("100")
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "ICheckNroCart -> flagPreCEC is required",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.NullPointerException: flagPreCEC is required",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `Check return CheckCart PRE_CEC_EXISTENT if flagPreCEC is true`() =
        runTest {
            whenever(
                checkNetwork.isConnected()
            ).thenReturn(
                true
            )
            whenever(
                token()
            ).thenReturn(
                Result.success("token")
            )
            whenever(
                equipRepository.checkByNroCart("token", 100)
            ).thenReturn(
                Result.success(
                    Equip(
                        id = 1,
                        nro = 100,
                        idOperClass = 1,
                        type = TypeEquip.CART,
                        tag = "",
                        flagPreCEC = true
                    )
                )
            )
            val result = usecase("100")
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                Pair(CheckCart.PRE_CEC_EXISTENT, null),
                result.getOrNull()!!
            )
        }

    @Test
    fun `Check return failure if have error in Repository `() =
        runTest {
            whenever(
                checkNetwork.isConnected()
            ).thenReturn(
                true
            )
            whenever(
                token()
            ).thenReturn(
                Result.success("token")
            )
            whenever(
                equipRepository.checkByNroCart("token", 100)
            ).thenReturn(
                Result.success(
                    Equip(
                        id = 1,
                        nro = 100,
                        idOperClass = 1,
                        type = TypeEquip.CART,
                        tag = "",
                        flagPreCEC = false,
                        nroCEC = 123456
                    )
                )
            )
            val result = usecase("100")
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "ICheckNroCart -> dateHourCEC is required",
                result.exceptionOrNull()!!.message
            )
            assertEquals(
                "java.lang.NullPointerException: dateHourCEC is required",
                result.exceptionOrNull()!!.cause.toString()
            )
        }

    @Test
    fun `Check return CheckCart PENDING_WEIGHING if nroCEC is not null and dateHourCEC is not null`() =
        runTest {
            whenever(
                checkNetwork.isConnected()
            ).thenReturn(
                true
            )
            whenever(
                token()
            ).thenReturn(
                Result.success("token")
            )
            whenever(
                equipRepository.checkByNroCart("token", 100)
            ).thenReturn(
                Result.success(
                    Equip(
                        id = 1,
                        nro = 100,
                        idOperClass = 1,
                        type = TypeEquip.CART,
                        tag = "",
                        flagPreCEC = false,
                        nroCEC = 123456,
                        dateHourCEC = Date(1792410797000)
                    )
                )
            )
            val result = usecase("100")
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                Pair(
                    CheckCart.PENDING_WEIGHING,
                    CECModel(
                        "123456",
                        "19/10/2026 08:53"
                    )
                ),
                result.getOrNull()!!
            )
        }

    @Test
    fun `Check return CheckCart OK if nroCEC is null, dateHourCEC is null and flagPreCEC is false`() =
        runTest {
            whenever(
                checkNetwork.isConnected()
            ).thenReturn(
                true
            )
            whenever(
                token()
            ).thenReturn(
                Result.success("token")
            )
            whenever(
                equipRepository.checkByNroCart("token", 100)
            ).thenReturn(
                Result.success(
                    Equip(
                        id = 1,
                        nro = 100,
                        idOperClass = 1,
                        type = TypeEquip.CART,
                        tag = "",
                        flagPreCEC = false,
                        nroCEC = null,
                        dateHourCEC = null
                    )
                )
            )
            val result = usecase("100")
            assertEquals(
                true,
                result.isSuccess
            )
            assertEquals(
                Pair(CheckCart.OK, null),
                result.getOrNull()!!
            )
        }

}