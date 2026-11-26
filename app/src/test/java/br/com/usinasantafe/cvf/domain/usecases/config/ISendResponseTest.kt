package br.com.usinasantafe.cvf.domain.usecases.config

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import br.com.usinasantafe.cvf.TestApp
import br.com.usinasantafe.cvf.domain.entities.variable.Config
import br.com.usinasantafe.cvf.domain.repositories.variable.ConfigRepository
import br.com.usinasantafe.cvf.domain.usecases.common.Location
import br.com.usinasantafe.cvf.domain.usecases.common.Token
import br.com.usinasantafe.cvf.utils.resultFailure
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mock
import org.mockito.kotlin.atLeastOnce
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config as RoboConfig
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@RoboConfig(sdk = [34], application = TestApp::class)
class ISendResponseTest {

    private val configRepository = mock<ConfigRepository>()
    private val token = mock<Token>()
    private lateinit var context: Context
    private lateinit var usecase: ISendResponse
    private lateinit var location: Location

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        usecase = ISendResponse(
            configRepository = configRepository,
            token = token,
            location = location
        )
    }

    @Test
    fun `Check return failure if have error in Token`() =
        runTest {
            whenever(
                token()
            ).thenReturn(
                resultFailure(
                    "Token",
                    "-",
                    Exception()
                )
            )
            val result = usecase()
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "ISendResponse -> Token",
                result.exceptionOrNull()!!.message
            )
        }

    @Test
    fun `Check return failure if have error in ConfigRepository get`() =
        runTest {
            whenever(
                token()
            ).thenReturn(
                Result.success("token")
            )
            whenever(
                configRepository.get()
            ).thenReturn(
                resultFailure(
                    "IConfigRepository.get",
                    "-",
                    Exception()
                )
            )
            val result = usecase()
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "ISendResponse -> IConfigRepository.get",
                result.exceptionOrNull()!!.message
            )
        }

    @Test
    fun `Check return failure if have error in ConfigRepository sendResponse`() =
        runTest {
            whenever(
                token()
            ).thenReturn(
                Result.success("token")
            )
            val config = Config(idServ = 1)
            whenever(
                configRepository.get()
            ).thenReturn(
                Result.success(config)
            )
            whenever(
                configRepository.sendResponse("token", config)
            ).thenReturn(
                resultFailure(
                    "IConfigRepository.sendResponse",
                    "-",
                    Exception()
                )
            )
            val result = usecase()
            assertEquals(
                true,
                result.isFailure
            )
            assertEquals(
                "ISendResponse -> IConfigRepository.sendResponse",
                result.exceptionOrNull()!!.message
            )
        }

    @Test
    fun `Check return correct if function execute successfully`() =
        runTest {
            whenever(
                token()
            ).thenReturn(
                Result.success("token")
            )
            val config = Config(idServ = 1)
            whenever(
                configRepository.get()
            ).thenReturn(
                Result.success(config)
            )
            whenever(
                configRepository.sendResponse("token", config)
            ).thenReturn(
                Result.success(Unit)
            )
            val result = usecase()
            verify(configRepository, atLeastOnce()).sendResponse("token", config)
            assertEquals(
                true,
                result.isSuccess
            )
        }
}
