package br.com.usinasantafe.cvf.presenter.view.configuration.config

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.usinasantafe.cvf.domain.repositories.variable.ConfigRepository
import br.com.usinasantafe.cvf.domain.usecases.config.GetConfig
import br.com.usinasantafe.cvf.domain.usecases.config.SetFinishUpdateAllTable
import br.com.usinasantafe.cvf.domain.usecases.config.UpdateConfig
import br.com.usinasantafe.cvf.domain.usecases.manager.CheckStatusManager
import br.com.usinasantafe.cvf.domain.usecases.update.UpdateTableColab
import br.com.usinasantafe.cvf.domain.usecases.update.UpdateTableEquip
import br.com.usinasantafe.cvf.domain.usecases.update.UpdateTableFront
import br.com.usinasantafe.cvf.domain.usecases.update.UpdateTableRelease
import br.com.usinasantafe.cvf.lib.Errors
import br.com.usinasantafe.cvf.lib.LevelUpdate
import br.com.usinasantafe.cvf.lib.TypeInput
import br.com.usinasantafe.cvf.utils.UiStateWithStatusUpdate
import br.com.usinasantafe.cvf.utils.UiStatusStateUpdate
import br.com.usinasantafe.cvf.utils.collectUpdateStep
import br.com.usinasantafe.cvf.utils.executeUpdateSteps
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import br.com.usinasantafe.cvf.utils.onFailureUpdate
import br.com.usinasantafe.cvf.utils.onSuccessUpdateFinish
import br.com.usinasantafe.cvf.utils.sizeUpdate
import br.com.usinasantafe.cvf.utils.withFailure
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConfigState(
    val flagReturn: Boolean = false,
    val number: String = "",
    val password: String = "",
    val version: String = "",
    val typeInput: TypeInput = TypeInput.TYPING,
    override val status: UiStatusStateUpdate = UiStatusStateUpdate()
) : UiStateWithStatusUpdate<ConfigState> {

    override fun copyWithStatus(status: UiStatusStateUpdate): ConfigState =
        copy(status = status)

}

@HiltViewModel
class ConfigViewModel @Inject constructor(
    private val getConfig: GetConfig,
    private val updateConfig: UpdateConfig,
    private val setFinishUpdateAllTable: SetFinishUpdateAllTable,
    private val updateTableColab: UpdateTableColab,
    private val updateTableEquip: UpdateTableEquip,
    private val updateTableFront: UpdateTableFront,
    private val updateTableRelease: UpdateTableRelease,
    private val checkStatusManager: CheckStatusManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConfigState())
    val uiState = _uiState.asStateFlow()

    private val state get() = uiState.value

    private fun updateState(block: ConfigState.() -> ConfigState) {
        _uiState.update(block)
    }

    fun onCloseDialog() = updateState {
        val flag = (status.levelUpdate == LevelUpdate.FINISH_UPDATE_COMPLETED)
        copy(status = status.copy(flagDialog = false, flagFailure = false, flagAccess = flag))
    }

    fun onNumberChanged(v: String) = updateState { copy(number = v) }
    fun onPasswordChanged(v: String) = updateState { copy(password = v) }
    fun onVersionChanged(v: String) = updateState { copy(version = v) }
    fun onTypeInputChanged(v: TypeInput) = updateState { copy(typeInput = v) }

    private fun ConfigState.isValid() = number.isNotBlank() && password.isNotBlank()

    fun recover() = viewModelScope.launch {

        data class RecoverConfig(
            val number: String,
            val password: String,
            val typeInput: TypeInput,
            val flagReturn: Boolean
        )

        runCatching {
            val config = getConfig().getOrThrow()
            val flagReturn = checkStatusManager().getOrThrow()
            RecoverConfig(
                number = config?.number ?: "",
                password = config?.password ?: "",
                typeInput = config?.typeInput ?: TypeInput.TYPING,
                flagReturn = flagReturn
            )
        }
            .onSuccess {
                updateState { copy(number = it.number, password = it.password, typeInput = it.typeInput, flagReturn = it.flagReturn) }
            }
            .onFailureUpdate(::updateState)
    }

    fun onSaveAndUpdate() = viewModelScope.launch {
        if (!state.isValid()) {
            updateState { withFailure(Errors.FIELD_EMPTY) }
            return@launch
        }

        val ok = updateConfig(state.number, state.password, state.version, state.typeInput)
            .collectUpdateStep(getClassAndMethod(), state.status, true) { status ->
                updateState { copyWithStatus(status) }
            }

        if (ok) {
            updateAllDatabase().collect { _uiState.value = it }
            if (!state.status.flagFailure) {
                setFinishUpdateAllTable(true)
                    .onSuccessUpdateFinish(::updateState)
                    .onFailureUpdate(::updateState, Errors.UPDATE, true)
            }
        }
    }

    suspend fun updateAllDatabase(): Flow<ConfigState> {
        return executeUpdateSteps(
            steps = listUpdate(),
            getState = { _uiState.value },
            getStatus = { it.status },
            copyStateWithStatus = { state, status -> state.copy(status = status) },
            classAndMethod = getClassAndMethod(),
            flagUpdateFinish = false,
            flagProgressOnFailure = true
        )
    }

    suspend fun listUpdate() : List<Flow<UiStatusStateUpdate>> {
        val tables = listOf(
            updateTableColab::invoke,
            updateTableEquip::invoke,
            updateTableFront::invoke,
            updateTableRelease::invoke
        )
        val sizeAllTables = sizeUpdate(tables.size.toFloat())
        return tables.mapIndexed { index, useCase ->
            useCase(sizeAllTables, (index + 1).toFloat())
        }
    }
}
