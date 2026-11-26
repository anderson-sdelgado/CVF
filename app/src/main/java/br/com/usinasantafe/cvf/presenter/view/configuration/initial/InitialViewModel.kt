package br.com.usinasantafe.cvf.presenter.view.configuration.initial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.usinasantafe.cvf.domain.usecases.common.UpdateInitial
import br.com.usinasantafe.cvf.domain.usecases.config.SetFinishUpdateAllTable
import br.com.usinasantafe.cvf.domain.usecases.config.SetTokenFCM
import com.google.android.gms.tasks.Tasks
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import br.com.usinasantafe.cvf.domain.usecases.update.UpdateTableColab
import br.com.usinasantafe.cvf.domain.usecases.update.UpdateTableEquip
import br.com.usinasantafe.cvf.domain.usecases.update.UpdateTableFront
import br.com.usinasantafe.cvf.domain.usecases.update.UpdateTableRelease
import br.com.usinasantafe.cvf.lib.Errors
import br.com.usinasantafe.cvf.lib.LevelUpdate
import br.com.usinasantafe.cvf.presenter.view.configuration.config.ConfigState
import br.com.usinasantafe.cvf.utils.UiStateWithStatusUpdate
import br.com.usinasantafe.cvf.utils.UiStatusStateUpdate
import br.com.usinasantafe.cvf.utils.collectUpdateStep
import br.com.usinasantafe.cvf.utils.executeUpdateSteps
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import br.com.usinasantafe.cvf.utils.onFailureUpdate
import br.com.usinasantafe.cvf.utils.onSuccessUpdateAccess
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

data class InitialState(
    val token: String = "",
    val password: String = "",
    val version: String = "",
    override val status: UiStatusStateUpdate = UiStatusStateUpdate()
) : UiStateWithStatusUpdate<InitialState> {

    override fun copyWithStatus(status: UiStatusStateUpdate): InitialState =
        copy(status = status)

}

@HiltViewModel
class InitialViewModel @Inject constructor(
    private val updateInitial: UpdateInitial,
    private val updateTableColab: UpdateTableColab,
    private val updateTableEquip: UpdateTableEquip,
    private val updateTableFront: UpdateTableFront,
    private val updateTableRelease: UpdateTableRelease,
    private val setFinishUpdateAllTable: SetFinishUpdateAllTable,
    private val setTokenFCM: SetTokenFCM,
) : ViewModel() {

    fun fetchTokenFCM() = viewModelScope.launch {
        runCatching {
            withContext(Dispatchers.IO) {
                val token = Tasks.await(FirebaseMessaging.getInstance().getToken())
                setTokenFCM(token).getOrThrow()
            }
        }
            .onFailureUpdate(::updateState)
    }

    private val _uiState = MutableStateFlow(InitialState())
    val uiState = _uiState.asStateFlow()

    private val state get() = uiState.value

    private fun updateState(block: InitialState.() -> InitialState) {
        _uiState.update(block)
    }

    fun onCloseDialog() = updateState {
        val flag = (status.levelUpdate == LevelUpdate.FINISH_UPDATE_COMPLETED)
        copy(status = status.copy(flagDialog = false, flagFailure = false, flagAccess = flag))
    }

    fun onTokenChanged(token: String) {
        val filtered = token.filter { it.isLetterOrDigit() }.uppercase()
        if (filtered.length <= 6) updateState { copy(token = filtered) }
    }

    fun onPasswordChanged(v: String) = updateState { copy(password = v) }
    fun onVersionChanged(v: String) = updateState { copy(version = v) }

    private fun InitialState.isValid() = token.isNotBlank() && password.isNotBlank()

    fun onAccess() = viewModelScope.launch {
        if (!state.isValid()) {
            updateState { withFailure(Errors.FIELD_EMPTY) }
            return@launch
        }

        val ok = updateInitial(state.token, state.password, state.version)
            .collectUpdateStep(getClassAndMethod(), state.status) { status ->
                updateState { copyWithStatus(status) }
            }

        if (ok) {
            updateAllDatabase().collect { _uiState.value = it }
            if (!state.status.flagFailure) {
                setFinishUpdateAllTable()
                    .onSuccessUpdateAccess(::updateState)
                    .onFailureUpdate(::updateState, Errors.UPDATE)
            }
        }
    }

    suspend fun updateAllDatabase(): Flow<InitialState> {
        return executeUpdateSteps(
            steps = listUpdate(),
            getState = { _uiState.value },
            getStatus = { it.status },
            copyStateWithStatus = { state, status -> state.copy(status = status) },
            classAndMethod = getClassAndMethod(),
            flagUpdateFinish = false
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
