package br.com.usinasantafe.cvf.domain.usecases.common

import br.com.usinasantafe.cvf.domain.entities.variable.Config
import br.com.usinasantafe.cvf.domain.entities.variable.Manager
import br.com.usinasantafe.cvf.domain.repositories.variable.ConfigRepository
import br.com.usinasantafe.cvf.domain.repositories.variable.ManagerRepository
import br.com.usinasantafe.cvf.lib.Errors
import br.com.usinasantafe.cvf.lib.LevelUpdate
import br.com.usinasantafe.cvf.utils.UiStatusStateUpdate
import br.com.usinasantafe.cvf.utils.resultFailure
import br.com.usinasantafe.cvf.utils.updatePercentage
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals

class IUpdateInitialTest {

    private val configRepository = mock<ConfigRepository>()
    private val managerRepository = mock<ManagerRepository>()
    private val location = mock<Location>()
    private val usecase = IUpdateInitial(
        configRepository = configRepository,
        managerRepository = managerRepository,
        location = location
    )

    @Test
    fun `Check return failure if have error in ConfigRepository initialSend`() =
        runTest {
            whenever(
                configRepository.initialSend(
                    any()
                )
            ).thenReturn(
                resultFailure(
                    "IConfigRepository.initialSend",
                    "-",
                    Exception()
                )
            )
            val result = usecase(
                "ABCDEF",
                "12345",
                "1.00",
                3f
            )
            val list = result.toList()
            assertEquals(
                2,
                list.count()
            )
            assertEquals(
                UiStatusStateUpdate(
                    flagProgress = true,
                    levelUpdate = LevelUpdate.GET_TOKEN,
                    currentProgress = updatePercentage(1f, 1f, 3f)
                ),
                list[0]
            )
            assertEquals(
                UiStatusStateUpdate(
                    errors = Errors.TOKEN,
                    flagDialog = true,
                    flagFailure = true,
                    failure = "IUpdateInitial -> IConfigRepository.initialSend -> java.lang.Exception",
                    currentProgress = 1f,
                ),
                list[1]
            )
        }

    @Test
    fun `Check return failure if have error in ConfigRepository save`() =
        runTest {
            val config = Config(
                token = "ABCDEF",
                password = "12345",
                idServ = 1,
                manager = Manager(1, 2, 3)
            )
            whenever(
                configRepository.initialSend(
                    any()
                )
            ).thenReturn(
                Result.success(config)
            )
            whenever(
                configRepository.save(config)
            ).thenReturn(
                resultFailure(
                    "IConfigRepository.save",
                    "-",
                    Exception()
                )
            )
            val result = usecase(
                "ABCDEF",
                "12345",
                "1.00",
                3f
            )
            val list = result.toList()
            assertEquals(
                3,
                list.count()
            )
            assertEquals(
                UiStatusStateUpdate(
                    flagProgress = true,
                    levelUpdate = LevelUpdate.GET_TOKEN,
                    currentProgress = updatePercentage(1f, 1f, 3f)
                ),
                list[0]
            )
            assertEquals(
                UiStatusStateUpdate(
                    flagProgress = true,
                    levelUpdate = LevelUpdate.SAVE_TOKEN,
                    currentProgress = updatePercentage(2f, 1f, 3f)
                ),
                list[1]
            )
            assertEquals(
                UiStatusStateUpdate(
                    errors = Errors.TOKEN,
                    flagDialog = true,
                    flagFailure = true,
                    failure = "IUpdateInitial -> IConfigRepository.save -> java.lang.Exception",
                    currentProgress = 1f,
                ),
                list[2]
            )
        }

    @Test
    fun `Check return failure if have error in ManagerRepository save`() =
        runTest {
            val config = Config(
                token = "ABCDEF",
                password = "12345",
                idServ = 1,
                manager = Manager(1, 2, 3)
            )
            whenever(
                configRepository.initialSend(
                    any()
                )
            ).thenReturn(
                Result.success(config)
            )
            whenever(
                configRepository.save(config)
            ).thenReturn(
                Result.success(Unit)
            )
            whenever(
                managerRepository.save(Manager(1, 2, 3))
            ).thenReturn(
                resultFailure(
                    "IManagerRepository.save",
                    "-",
                    Exception()
                )
            )
            val result = usecase(
                "ABCDEF",
                "12345",
                "1.00",
                3f
            )
            val list = result.toList()
            assertEquals(
                3,
                list.count()
            )
            assertEquals(
                UiStatusStateUpdate(
                    flagProgress = true,
                    levelUpdate = LevelUpdate.GET_TOKEN,
                    currentProgress = updatePercentage(1f, 1f, 3f)
                ),
                list[0]
            )
            assertEquals(
                UiStatusStateUpdate(
                    flagProgress = true,
                    levelUpdate = LevelUpdate.SAVE_TOKEN,
                    currentProgress = updatePercentage(2f, 1f, 3f)
                ),
                list[1]
            )
            assertEquals(
                UiStatusStateUpdate(
                    errors = Errors.TOKEN,
                    flagDialog = true,
                    flagFailure = true,
                    failure = "IUpdateInitial -> IManagerRepository.save -> java.lang.Exception",
                    currentProgress = 1f,
                ),
                list[2]
            )
        }

    @Test
    fun `Check return correct if function execute successfully`() =
        runTest {
            val config = Config(
                token = "ABCDEF",
                password = "12345",
                idServ = 1,
                manager = Manager(1, 2, 3)
            )
            whenever(
                configRepository.initialSend(
                    any()
                )
            ).thenReturn(
                Result.success(config)
            )
            whenever(
                configRepository.save(config)
            ).thenReturn(
                Result.success(Unit)
            )
            whenever(
                managerRepository.save(Manager(1, 2, 3))
            ).thenReturn(
                Result.success(Unit)
            )
            val result = usecase(
                "ABCDEF",
                "12345",
                "1.00",
                3f
            )
            val list = result.toList()
            assertEquals(
                3,
                list.count()
            )
            assertEquals(
                UiStatusStateUpdate(
                    flagProgress = true,
                    levelUpdate = LevelUpdate.GET_TOKEN,
                    currentProgress = updatePercentage(1f, 1f, 3f)
                ),
                list[0]
            )
            assertEquals(
                UiStatusStateUpdate(
                    flagProgress = true,
                    levelUpdate = LevelUpdate.SAVE_TOKEN,
                    currentProgress = updatePercentage(2f, 1f, 3f)
                ),
                list[1]
            )
            assertEquals(
                UiStatusStateUpdate(
                    flagProgress = true,
                    levelUpdate = LevelUpdate.FINISH_UPDATE_INITIAL,
                    currentProgress = updatePercentage(3f, 1f, 3f)
                ),
                list[2]
            )
        }
}
