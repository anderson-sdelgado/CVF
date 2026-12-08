package br.com.usinasantafe.cvf.presenter.view.note.truck

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.usinasantafe.cvf.domain.usecases.config.GetStatusSend
import br.com.usinasantafe.cvf.domain.usecases.config.GetTypeInput
import br.com.usinasantafe.cvf.domain.usecases.manager.GetTitleMenu
import br.com.usinasantafe.cvf.domain.usecases.note.DeleteNote
import br.com.usinasantafe.cvf.domain.usecases.note.GetNroTruck
import br.com.usinasantafe.cvf.domain.usecases.note.CheckNroTruck
import br.com.usinasantafe.cvf.domain.usecases.note.SetNroTruck
import br.com.usinasantafe.cvf.domain.usecases.note.GetNroEquipByTag
import br.com.usinasantafe.cvf.lib.CheckTruck
import br.com.usinasantafe.cvf.lib.Errors
import br.com.usinasantafe.cvf.lib.OptionMenu
import br.com.usinasantafe.cvf.lib.StatusSend
import br.com.usinasantafe.cvf.lib.TypeButton
import br.com.usinasantafe.cvf.lib.TypeInput
import br.com.usinasantafe.cvf.presenter.theme.addTextField
import br.com.usinasantafe.cvf.presenter.theme.clearTextField
import br.com.usinasantafe.cvf.utils.UiStateWithStatusUpdate
import br.com.usinasantafe.cvf.utils.UiStatusStateUpdate
import br.com.usinasantafe.cvf.utils.onFailureUpdate
import br.com.usinasantafe.cvf.utils.onSuccessUpdateAccess
import br.com.usinasantafe.cvf.utils.withFailure
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TruckState(
    val statusSend: StatusSend = StatusSend.SEND,
    val flagCheckDialog: Boolean = false,
    val flagMenu: Boolean = false,
    val optionMenu: OptionMenu = OptionMenu.DELETE,
    val descRelease: String = "",
    val text: String = "",
    val flagReturn: Boolean = false,
    val typeInput: TypeInput = TypeInput.TYPING,
    override val status: UiStatusStateUpdate = UiStatusStateUpdate()
) : UiStateWithStatusUpdate<TruckState> {

    override fun copyWithStatus(status: UiStatusStateUpdate): TruckState =
        copy(status = status)

}

@HiltViewModel
class TruckViewModel @Inject constructor(
    private val getStatusSend: GetStatusSend,
    private val getTitleMenu: GetTitleMenu,
    private val deleteNote: DeleteNote,
    private val getNroTruck: GetNroTruck,
    private val checkNroTruck: CheckNroTruck,
    private val setNroTruck: SetNroTruck,
    private val getTypeInput: GetTypeInput,
    private val getNroEquipByTag: GetNroEquipByTag
) : ViewModel() {

    private val _uiState = MutableStateFlow(TruckState())
    val uiState = _uiState.asStateFlow()

    private val state get() = uiState.value

    private fun updateState(block: TruckState.() -> TruckState) {
        _uiState.update(block)
    }

    fun onCloseDialog() = updateState { copy(status = status.copy(flagDialog = false, flagFailure = false)) }

    fun onCheckDialog(flag: Boolean) = updateState { copy(flagCheckDialog = flag) }

    init {
        observe()
    }

    private fun observe() {
        viewModelScope.launch {
            getTitleMenu()
                .catch {
                    updateState { withFailure(Errors.EXCEPTION) }
                }
                .collect {
                    updateState { copy(descRelease = it) }
                }
        }
        viewModelScope.launch {
            getStatusSend()
                .catch {
                    updateState { withFailure(Errors.EXCEPTION) }
                }
                .collect {
                    updateState { copy(statusSend = it) }
                }
        }
        viewModelScope.launch {
            getTypeInput()
                .catch {
                    updateState { withFailure(Errors.EXCEPTION) }
                }
                .collect {
                    updateState { copy(typeInput = it) }
                }
        }
    }

    fun onTagScanned(tag: String) = viewModelScope.launch {
        runCatching {
            val trimmedTag = tag.trim().trimStart('0')
            val nro = getNroEquipByTag(trimmedTag).getOrThrow()
            if (nro == null || nro == 0) {
                updateState { withFailure(Errors.TAG_INEXISTENT) }
                return@launch
            }
            updateState { copy(text = nro.toString()) }
        }
            .onFailureUpdate(::updateState)
    }

    fun recoverData() = viewModelScope.launch {
        runCatching {
            getNroTruck().getOrThrow() ?: ""
        }
            .onSuccess {
                updateState { copy(text = it, flagMenu = false) }
            }
            .onFailureUpdate(::updateState)
    }

    fun onOptionMenu(optionMenu: OptionMenu) = viewModelScope.launch {
        runCatching {
            optionMenu == OptionMenu.DELETE
        }
            .onSuccess { check ->
                updateState {
                    copy(optionMenu = optionMenu, flagMenu = !check, flagCheckDialog = check)
                }
            }
            .onFailureUpdate(::updateState)
    }

    fun delete() = viewModelScope.launch {
        runCatching {
            deleteNote().getOrThrow()
        }
            .onSuccess {
                updateState { copy(flagMenu = true, flagCheckDialog = false) }
            }
            .onFailureUpdate(::updateState)
    }

    fun onTextField(text: String, typeButton: TypeButton) {
        when (typeButton) {
            TypeButton.NUMERIC -> updateState { copy(text = addTextField(this.text, text)) }
            TypeButton.CLEAN -> updateState { copy(text = clearTextField(this.text, state.typeInput)) }
            TypeButton.OK -> set()
            TypeButton.CANCEL -> updateState { copy(flagReturn = true) }
        }
    }

    fun set() = viewModelScope.launch {
        runCatching {
            if (state.text.isEmpty()) {
                updateState { withFailure(Errors.FIELD_EMPTY) }
                return@launch
            }
            updateState { copy(status = status.copy(flagProgress = true)) }
            val check = checkNroTruck(state.text).getOrThrow()
            when (check) {
                CheckTruck.OK -> setNroTruck(state.text).getOrThrow()
                CheckTruck.INVALID -> {
                    updateState { withFailure(Errors.INVALID) }
                    return@launch
                }
                CheckTruck.RELEASE_AND_FRONT_INVALID -> {
                    updateState { withFailure(Errors.RELEASE_AND_FRONT_INVALID) }
                    return@launch
                }
                CheckTruck.PRE_CEC_EXISTENT -> {
                    updateState { withFailure(Errors.PRE_CEC_EXISTENT) }
                    return@launch
                }
            }
        }
            .onSuccessUpdateAccess(::updateState)
            .onFailureUpdate(::updateState)
    }

}
