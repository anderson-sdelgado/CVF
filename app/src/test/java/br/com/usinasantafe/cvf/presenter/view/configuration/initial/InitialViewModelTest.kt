package br.com.usinasantafe.cvf.presenter.view.configuration.initial

import br.com.usinasantafe.cvf.MainDispatcherRule
import br.com.usinasantafe.cvf.domain.usecases.common.UpdateInitial
import br.com.usinasantafe.cvf.domain.usecases.config.SetFinishUpdateAllTable
import br.com.usinasantafe.cvf.domain.usecases.config.SetTokenFCM
import br.com.usinasantafe.cvf.domain.usecases.update.UpdateTableColab
import br.com.usinasantafe.cvf.domain.usecases.update.UpdateTableEquip
import br.com.usinasantafe.cvf.domain.usecases.update.UpdateTableFront
import br.com.usinasantafe.cvf.domain.usecases.update.UpdateTableRelease
import br.com.usinasantafe.cvf.lib.Errors
import br.com.usinasantafe.cvf.lib.LevelUpdate
import br.com.usinasantafe.cvf.utils.UiStatusStateUpdate
import br.com.usinasantafe.cvf.utils.percentage
import br.com.usinasantafe.cvf.utils.resultFailure
import br.com.usinasantafe.cvf.utils.sizeUpdate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.atLeastOnce
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals

@ExperimentalCoroutinesApi
class InitialViewModelTest {

    @ExperimentalCoroutinesApi
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val updateInitial = mock<UpdateInitial>()
    private val setFinishUpdateAllTable = mock<SetFinishUpdateAllTable>()
    private val updateTableColab = mock<UpdateTableColab>()
    private val updateTableEquip = mock<UpdateTableEquip>()
    private val updateTableFront = mock<UpdateTableFront>()
    private val updateTableRelease = mock<UpdateTableRelease>()
    private val setTokenFCM = mock<SetTokenFCM>()
    private var tableList = mutableListOf<String>()

    private val viewModel = InitialViewModel(
        updateInitial = updateInitial,
        updateTableColab = updateTableColab,
        updateTableEquip = updateTableEquip,
        updateTableFront = updateTableFront,
        updateTableRelease = updateTableRelease,
        setFinishUpdateAllTable = setFinishUpdateAllTable,
        setTokenFCM = setTokenFCM
    )

    private val qtdTable = 4f

    @Test
    fun `onAccess - Check return failure if token or password is empty`() =
        runTest {
            viewModel.onAccess()
            val uiState = viewModel.uiState.value
            assertEquals(
                true,
                uiState.status.flagDialog
            )
            assertEquals(
                true,
                uiState.status.flagFailure
            )
            assertEquals(
                Errors.FIELD_EMPTY,
                uiState.status.errors
            )
        }

    @Test
    fun `onAccess - Check return failure if have error in UpdateInitial`() =
        runTest {
            whenever(
                updateInitial(
                    "ABCDEF",
                    "12345",
                    "",
                    3f,
                    1f
                )
            ).thenReturn(
                flowOf(
                    UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.GET_TOKEN,
                        currentProgress = 0.33f
                    ),
                    UiStatusStateUpdate(
                        errors = Errors.TOKEN,
                        flagDialog = true,
                        flagFailure = true,
                        failure = "UpdateInitial -> java.lang.NullPointerException"
                    )
                )
            )
            val result = updateInitial("ABCDEF", "12345", "", 3f, 1f).toList()
            assertEquals(
                2,
                result.count()
            )
            assertEquals(
                UiStatusStateUpdate(
                    flagProgress = true,
                    levelUpdate = LevelUpdate.GET_TOKEN,
                    currentProgress = 0.33f
                ),
                result[0]
            )
            assertEquals(
                UiStatusStateUpdate(
                    errors = Errors.TOKEN,
                    flagDialog = true,
                    flagFailure = true,
                    failure = "UpdateInitial -> java.lang.NullPointerException"
                ),
                result[1]
            )
            viewModel.onTokenChanged("abcdef")
            viewModel.onPasswordChanged("12345")
            viewModel.onAccess()
            val initialState = viewModel.uiState.value
            assertEquals(
                InitialState(
                    token = "ABCDEF",
                    password = "12345",
                    version = "",
                    status = UiStatusStateUpdate(
                        errors = Errors.TOKEN,
                        flagFailure = true,
                        flagDialog = true,
                        flagProgress = true,
                        currentProgress = 1f,
                        failure = "InitialViewModel.onAccess -> UpdateInitial -> java.lang.NullPointerException",
                    )
                ),
                initialState
            )
        }

    @Test
    fun `update - Check return failure if have error in UpdateTableColab`() =
        runTest {
            val qtdBefore = 0f
            val sizeAllTables = sizeUpdate(qtdTable)
            whenever(
                updateInitial(
                    "ABCDEF",
                    "12345",
                    "",
                    3f,
                    1f
                )
            ).thenReturn(
                flowOf(
                    UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.GET_TOKEN,
                        currentProgress = 0.33f
                    )
                )
            )
            whenever(
                updateTableColab(
                    sizeAll = sizeAllTables,
                    count = 1f
                )
            ).thenReturn(
                flowOf(
                    UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.RECOVERY,
                        tableUpdate = "tb_colab",
                        currentProgress = percentage(((qtdBefore * 3) + 1), qtdTable)
                    ),
                    UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagDialog = true,
                        flagFailure = true,
                        failure = "CleanColab -> java.lang.NullPointerException",
                    )
                )
            )
            val result = viewModel.updateAllDatabase().toList()
            assertEquals(
                ((qtdBefore * 3) + 2).toInt(),
                result.count()
            )
            assertEquals(
                InitialState(
                    status = UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.RECOVERY,
                        tableUpdate = "tb_colab",
                        currentProgress = percentage(((qtdBefore * 3) + 1), qtdTable)
                    )
                ),
                result[(qtdBefore * 3).toInt()]
            )
            assertEquals(
                InitialState(
                    status = UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagDialog = true,
                        flagFailure = true,
                        flagProgress = true,
                        currentProgress = 1f,
                        failure = "InitialViewModel.updateAllDatabase -> CleanColab -> java.lang.NullPointerException",
                    )
                ),
                result[((qtdBefore * 3) + 1).toInt()]
            )
            viewModel.onTokenChanged("ABCDEF")
            viewModel.onPasswordChanged("12345")
            viewModel.onAccess()
            val initialState = viewModel.uiState.value
            assertEquals(
                InitialState(
                    token = "ABCDEF",
                    password = "12345",
                    version = "",
                    status = UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagFailure = true,
                        flagDialog = true,
                        flagProgress = true,
                        currentProgress = 1f,
                        failure = "InitialViewModel.onAccess -> InitialViewModel.updateAllDatabase -> CleanColab -> java.lang.NullPointerException",
                    )
                ),
                initialState
            )
        }

    @Test
    fun `update - Check return failure if have error in UpdateTableEquip`() =
        runTest {
            val qtdBefore = 1f
            whenever(
                updateInitial(
                    "ABCDEF",
                    "12345",
                    "",
                    3f,
                    1f
                )
            ).thenReturn(
                flowOf(
                    UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.GET_TOKEN,
                        currentProgress = 0.33f
                    )
                )
            )
            wheneverSuccess(qtdBefore)
            whenever(
                updateTableEquip(
                    sizeAll = sizeUpdate(qtdTable),
                    count = (qtdBefore + 1)
                )
            ).thenReturn(
                flowOf(
                    UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.RECOVERY,
                        tableUpdate = "tb_equip",
                        currentProgress = percentage(((qtdBefore * 3) + 1), qtdTable)
                    ),
                    UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagDialog = true,
                        flagFailure = true,
                        failure = "CleanEquip -> java.lang.NullPointerException",
                    )
                )
            )
            val result = viewModel.updateAllDatabase().toList()
            assertEquals(
                ((qtdBefore * 3) + 2).toInt(),
                result.count()
            )
            checkResultUpdate(qtdBefore, result)
            assertEquals(
                InitialState(
                    status = UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.RECOVERY,
                        tableUpdate = "tb_equip",
                        currentProgress = percentage(((qtdBefore * 3) + 1), qtdTable)
                    )
                ),
                result[(qtdBefore * 3).toInt()]
            )
            assertEquals(
                InitialState(
                    status = UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagDialog = true,
                        flagFailure = true,
                        flagProgress = true,
                        currentProgress = 1f,
                        failure = "InitialViewModel.updateAllDatabase -> CleanEquip -> java.lang.NullPointerException",
                    )
                ),
                result[((qtdBefore * 3) + 1).toInt()]
            )
            viewModel.onTokenChanged("ABCDEF")
            viewModel.onPasswordChanged("12345")
            viewModel.onAccess()
            val initialState = viewModel.uiState.value
            assertEquals(
                InitialState(
                    token = "ABCDEF",
                    password = "12345",
                    version = "",
                    status = UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagFailure = true,
                        flagDialog = true,
                        flagProgress = true,
                        currentProgress = 1f,
                        failure = "InitialViewModel.onAccess -> InitialViewModel.updateAllDatabase -> CleanEquip -> java.lang.NullPointerException",
                    )
                ),
                initialState
            )
        }

    @Test
    fun `update - Check return failure if have error in UpdateTableFront`() =
        runTest {
            val qtdBefore = 2f
            whenever(
                updateInitial(
                    "ABCDEF",
                    "12345",
                    "",
                    3f,
                    1f
                )
            ).thenReturn(
                flowOf(
                    UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.GET_TOKEN,
                        currentProgress = 0.33f
                    )
                )
            )
            wheneverSuccess(qtdBefore)
            whenever(
                updateTableFront(
                    sizeAll = sizeUpdate(qtdTable),
                    count = (qtdBefore + 1)
                )
            ).thenReturn(
                flowOf(
                    UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.RECOVERY,
                        tableUpdate = "tb_front",
                        currentProgress = percentage(((qtdBefore * 3) + 1), qtdTable)
                    ),
                    UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagDialog = true,
                        flagFailure = true,
                        failure = "CleanFront -> java.lang.NullPointerException",
                    )
                )
            )
            val result = viewModel.updateAllDatabase().toList()
            assertEquals(
                ((qtdBefore * 3) + 2).toInt(),
                result.count()
            )
            checkResultUpdate(qtdBefore, result)
            assertEquals(
                InitialState(
                    status = UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.RECOVERY,
                        tableUpdate = "tb_front",
                        currentProgress = percentage(((qtdBefore * 3) + 1), qtdTable)
                    )
                ),
                result[(qtdBefore * 3).toInt()]
            )
            assertEquals(
                InitialState(
                    status = UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagDialog = true,
                        flagFailure = true,
                        flagProgress = true,
                        currentProgress = 1f,
                        failure = "InitialViewModel.updateAllDatabase -> CleanFront -> java.lang.NullPointerException",
                    )
                ),
                result[((qtdBefore * 3) + 1).toInt()]
            )
            viewModel.onTokenChanged("ABCDEF")
            viewModel.onPasswordChanged("12345")
            viewModel.onAccess()
            val initialState = viewModel.uiState.value
            assertEquals(
                InitialState(
                    token = "ABCDEF",
                    password = "12345",
                    version = "",
                    status = UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagFailure = true,
                        flagDialog = true,
                        flagProgress = true,
                        currentProgress = 1f,
                        failure = "InitialViewModel.onAccess -> InitialViewModel.updateAllDatabase -> CleanFront -> java.lang.NullPointerException",
                    )
                ),
                initialState
            )
        }

    @Test
    fun `update - Check return failure if have error in UpdateTableRelease`() =
        runTest {
            val qtdBefore = 3f
            whenever(
                updateInitial(
                    "ABCDEF",
                    "12345",
                    "",
                    3f,
                    1f
                )
            ).thenReturn(
                flowOf(
                    UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.GET_TOKEN,
                        currentProgress = 0.33f
                    )
                )
            )
            wheneverSuccess(qtdBefore)
            whenever(
                updateTableRelease(
                    sizeAll = sizeUpdate(qtdTable),
                    count = (qtdBefore + 1)
                )
            ).thenReturn(
                flowOf(
                    UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.RECOVERY,
                        tableUpdate = "tb_release",
                        currentProgress = percentage(((qtdBefore * 3) + 1), qtdTable)
                    ),
                    UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagDialog = true,
                        flagFailure = true,
                        failure = "CleanRelease -> java.lang.NullPointerException",
                    )
                )
            )
            val result = viewModel.updateAllDatabase().toList()
            assertEquals(
                ((qtdBefore * 3) + 2).toInt(),
                result.count()
            )
            checkResultUpdate(qtdBefore, result)
            assertEquals(
                InitialState(
                    status = UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.RECOVERY,
                        tableUpdate = "tb_release",
                        currentProgress = percentage(((qtdBefore * 3) + 1), qtdTable)
                    )
                ),
                result[(qtdBefore * 3).toInt()]
            )
            assertEquals(
                InitialState(
                    status = UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagDialog = true,
                        flagFailure = true,
                        flagProgress = true,
                        currentProgress = 1f,
                        failure = "InitialViewModel.updateAllDatabase -> CleanRelease -> java.lang.NullPointerException",
                    )
                ),
                result[((qtdBefore * 3) + 1).toInt()]
            )
            viewModel.onTokenChanged("ABCDEF")
            viewModel.onPasswordChanged("12345")
            viewModel.onAccess()
            val initialState = viewModel.uiState.value
            assertEquals(
                InitialState(
                    token = "ABCDEF",
                    password = "12345",
                    version = "",
                    status = UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagFailure = true,
                        flagDialog = true,
                        flagProgress = true,
                        currentProgress = 1f,
                        failure = "InitialViewModel.onAccess -> InitialViewModel.updateAllDatabase -> CleanRelease -> java.lang.NullPointerException",
                    )
                ),
                initialState
            )
        }

    @Test
    fun `onAccess - Check return failure if have error in SetFinishUpdateAllTable`() =
        runTest {
            val qtdBefore = 4f
            whenever(
                updateInitial(
                    "ABCDEF",
                    "12345",
                    "",
                    3f,
                    1f
                )
            ).thenReturn(
                flowOf(
                    UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.GET_TOKEN,
                        currentProgress = 0.33f
                    )
                )
            )
            wheneverSuccess(qtdBefore)
            whenever(
                setFinishUpdateAllTable()
            ).thenReturn(
                resultFailure(
                    "ISetFinishUpdateAllTable",
                    "-",
                    Exception()
                )
            )
            val result = viewModel.updateAllDatabase().toList()
            assertEquals(
                (qtdBefore * 3).toInt(),
                result.count()
            )
            checkResultUpdate(qtdBefore, result)
            viewModel.onTokenChanged("ABCDEF")
            viewModel.onPasswordChanged("12345")
            viewModel.onAccess()
            val initialState = viewModel.uiState.value
            assertEquals(
                InitialState(
                    token = "ABCDEF",
                    password = "12345",
                    version = "",
                    status = UiStatusStateUpdate(
                        errors = Errors.UPDATE,
                        flagFailure = true,
                        flagDialog = true,
                        flagProgress = false,
                        currentProgress = 1f,
                        failure = "InitialViewModel.onAccess -> InitialViewModel.updateState -> ISetFinishUpdateAllTable -> java.lang.Exception",
                    )
                ),
                initialState
            )
        }

    @Test
    fun `onAccess - Check return correct if function execute successfully`() =
        runTest {
            val qtdBefore = 4f
            whenever(
                updateInitial(
                    "ABCDEF",
                    "12345",
                    "",
                    3f,
                    1f
                )
            ).thenReturn(
                flowOf(
                    UiStatusStateUpdate(
                        flagProgress = true,
                        levelUpdate = LevelUpdate.GET_TOKEN,
                        currentProgress = 0.33f
                    )
                )
            )
            wheneverSuccess(qtdBefore)
            val result = viewModel.updateAllDatabase().toList()
            assertEquals(
                (qtdBefore * 3).toInt(),
                result.count()
            )
            checkResultUpdate(qtdBefore, result)
            viewModel.onTokenChanged("ABCDEF")
            viewModel.onPasswordChanged("12345")
            viewModel.onAccess()
            val initialState = viewModel.uiState.value
            assertEquals(
                InitialState(
                    token = "ABCDEF",
                    password = "12345",
                    version = "",
                    status = UiStatusStateUpdate(
                        tableUpdate = "",
                        flagDialog = true,
                        flagProgress = false,
                        flagFailure = false,
                        levelUpdate = LevelUpdate.FINISH_UPDATE_COMPLETED,
                        currentProgress = 1f
                    )
                ),
                initialState
            )
            verify(setFinishUpdateAllTable, atLeastOnce()).invoke()
        }

    @Test
    fun `onTokenChanged - Check token formatting`() =
        runTest {
            viewModel.onTokenChanged("abc123!@#")
            assertEquals("ABC123", viewModel.uiState.value.token)
        }

    @Test
    fun `onPasswordChanged - Check password change`() =
        runTest {
            viewModel.onPasswordChanged("12345")
            assertEquals("12345", viewModel.uiState.value.password)
        }

    @Test
    fun `onVersionChanged - Check version change`() =
        runTest {
            viewModel.onVersionChanged("1.00")
            assertEquals("1.00", viewModel.uiState.value.version)
        }

    @Test
    fun `onCloseDialog - Check close dialog`() =
        runTest {
            viewModel.onCloseDialog()
            assertEquals(false, viewModel.uiState.value.status.flagDialog)
        }

    ///////////////////////////////////////////////////////////////////////////////////////

    private fun wheneverSuccess(posTable: Float) =
        runTest {
            var contUpdate = 0f
            var contWhenever = 0f
            val sizeAll = sizeUpdate(qtdTable)
            tableList = mutableListOf(
                "tb_colab", "tb_equip", "tb_front", "tb_release",
            )
            val updateFunctions = mutableListOf<
                    suspend (Float, Float) -> Flow<UiStatusStateUpdate>
                    >(
                { sizeAll, count -> updateTableColab(sizeAll, count) },
                { sizeAll, count -> updateTableEquip(sizeAll, count) },
                { sizeAll, count -> updateTableFront(sizeAll, count) },
                { sizeAll, count -> updateTableRelease(sizeAll, count) },
            )
            for (func in updateFunctions) {
                whenever(
                    func(
                        sizeAll,
                        ++contUpdate
                    )
                ).thenReturn(
                    flowOf(
                        UiStatusStateUpdate(
                            flagProgress = true,
                            levelUpdate = LevelUpdate.RECOVERY,
                            tableUpdate = tableList[contUpdate.toInt() - 1],
                            currentProgress = percentage(++contWhenever, sizeAll)
                        ),
                        UiStatusStateUpdate(
                            flagProgress = true,
                            levelUpdate = LevelUpdate.CLEAN,
                            tableUpdate = tableList[contUpdate.toInt() - 1],
                            currentProgress = percentage(++contWhenever, sizeAll)
                        ),
                        UiStatusStateUpdate(
                            flagProgress = true,
                            levelUpdate = LevelUpdate.SAVE,
                            tableUpdate = tableList[contUpdate.toInt() - 1],
                            currentProgress = percentage(++contWhenever, sizeAll)
                        ),
                    )
                )
                if(posTable == contUpdate) break
            }
        }

    private fun checkResultUpdate(posTable: Float, result: List<InitialState>) =
        runTest {
            val sizeAll = sizeUpdate(qtdTable)
            var contUpdate = 0f
            var count = 0
            for(table in tableList) {
                ++count
                assertEquals(
                    InitialState(
                        status = UiStatusStateUpdate(
                            flagProgress = true,
                            levelUpdate = LevelUpdate.RECOVERY,
                            tableUpdate = table,
                            currentProgress = percentage(count.toFloat(), sizeAll)
                        )
                    ),
                    result[count - 1]
                )
                ++count
                assertEquals(
                    InitialState(
                        status = UiStatusStateUpdate(
                            flagProgress = true,
                            levelUpdate = LevelUpdate.CLEAN,
                            tableUpdate = table,
                            currentProgress = percentage(count.toFloat(), sizeAll)
                        )
                    ),
                    result[count - 1]
                )
                ++count
                assertEquals(
                    InitialState(
                        status = UiStatusStateUpdate(
                            flagProgress = true,
                            levelUpdate = LevelUpdate.SAVE,
                            tableUpdate = table,
                            currentProgress = percentage(count.toFloat(), sizeAll)
                        )
                    ),
                    result[count - 1]
                )
                ++contUpdate
                if(posTable == contUpdate) break
            }
        }

}
