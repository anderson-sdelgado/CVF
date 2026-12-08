package br.com.usinasantafe.cvf.presenter.view.note.cart

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.usinasantafe.cvf.domain.usecases.config.GetStatusSend
import br.com.usinasantafe.cvf.domain.usecases.config.GetTypeInput
import br.com.usinasantafe.cvf.domain.usecases.manager.GetTitleMenu
import br.com.usinasantafe.cvf.domain.usecases.note.CheckNroCart
import br.com.usinasantafe.cvf.domain.usecases.note.DeleteNote
import br.com.usinasantafe.cvf.domain.usecases.note.GetNroCart
import br.com.usinasantafe.cvf.domain.usecases.note.GetTypeTruck
import br.com.usinasantafe.cvf.domain.usecases.manager.QtdLimitCart
import br.com.usinasantafe.cvf.domain.usecases.note.CheckInvertedCart
import br.com.usinasantafe.cvf.domain.usecases.note.CheckRepeatedCart
import br.com.usinasantafe.cvf.domain.usecases.note.SetNroCart
import br.com.usinasantafe.cvf.domain.usecases.note.GetNroEquipByTag
import br.com.usinasantafe.cvf.lib.CheckCart
import br.com.usinasantafe.cvf.lib.Errors
import br.com.usinasantafe.cvf.lib.FlowCart
import br.com.usinasantafe.cvf.lib.OptionMenu
import br.com.usinasantafe.cvf.lib.StatusSend
import br.com.usinasantafe.cvf.lib.TypeButton
import br.com.usinasantafe.cvf.lib.TypeInput
import br.com.usinasantafe.cvf.lib.TypeTruck
import br.com.usinasantafe.cvf.presenter.navigation.Args.POS_CART_ARG
import br.com.usinasantafe.cvf.presenter.theme.addTextField
import br.com.usinasantafe.cvf.presenter.theme.clearTextField
import br.com.usinasantafe.cvf.utils.UiStateWithStatusUpdate
import br.com.usinasantafe.cvf.utils.UiStatusStateUpdate
import br.com.usinasantafe.cvf.utils.onFailureUpdate
import br.com.usinasantafe.cvf.utils.withFailure
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartState(
    val statusSend: StatusSend = StatusSend.SEND,
    val flowCart: FlowCart = FlowCart.NORMAL,
    val flagCheckDialog: Boolean = false,
    val pos: Int = 0,
    val flagMenu: Boolean = false,
    val optionMenu: OptionMenu = OptionMenu.DELETE,
    val descRelease: String = "",
    val text: String = "",
    val nroCEC: String = "",
    val dateHourCEC: String = "",
    val flagReturn: Boolean = false,
    val flagFinish: Boolean = false,
    val typeInput: TypeInput = TypeInput.TYPING,
    override val status: UiStatusStateUpdate = UiStatusStateUpdate()
) : UiStateWithStatusUpdate<CartState> {

    override fun copyWithStatus(status: UiStatusStateUpdate): CartState =
        copy(status = status)

}

@HiltViewModel
class CartViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getStatusSend: GetStatusSend,
    private val getTitleMenu: GetTitleMenu,
    private val deleteNote: DeleteNote,
    private val getNroCart: GetNroCart,
    private val checkNroCart: CheckNroCart,
    private val setNroCart: SetNroCart,
    private val getTypeTruck: GetTypeTruck,
    private val qtdLimitCart: QtdLimitCart,
    private val checkRepeatedCart: CheckRepeatedCart,
    private val checkInvertedCart: CheckInvertedCart,
    private val getTypeInput: GetTypeInput,
    private val getNroEquipByTag: GetNroEquipByTag
) : ViewModel() {

    private val posCart: Int = savedStateHandle[POS_CART_ARG]!!

    private val _uiState = MutableStateFlow(CartState())
    val uiState = _uiState.asStateFlow()

    private val state get() = uiState.value

    private fun updateState(block: CartState.() -> CartState) {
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
            if (posCart > 0) posCart else 1
        }
            .onSuccess { get(it).join() }
            .onFailureUpdate(::updateState)
    }

    fun get(pos: Int) = viewModelScope.launch {
        data class RecoverDriver(
            val text: String,
            val pos: Int
        )
        runCatching {
            val text = getNroCart(pos).getOrThrow() ?: ""
            RecoverDriver(
                text = text,
                pos = pos
            )
        }
            .onSuccess {
                updateState { copy(text = it.text, pos = it.pos, flagMenu = false) }
            }
            .onFailureUpdate(::updateState)
    }

    fun ret() = viewModelScope.launch {
        runCatching {
            if(state.pos == 1) {
                updateState { copy(flagReturn = true) }
                return@launch
            }
        }
            .onSuccess { get(pos = state.pos - 1).join() }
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
            TypeButton.CANCEL -> ret()
        }
    }

    fun set() = viewModelScope.launch {
        runCatching {
            val typeTruck = getTypeTruck().getOrThrow()
            if((state.text.isEmpty()) && (typeTruck == TypeTruck.HAULAGE_TRUCK) && (state.pos == 1)) {
                updateState { withFailure(Errors.FIELD_EMPTY) }
                return@launch
            }
            if(state.text.isEmpty()) return@runCatching true
            updateState { copy(status = status.copy(flagProgress = true)) }
            val ret = checkNroCart(state.text).getOrThrow()
            val check = ret.first
            val cec = ret.second
            cec?.let {
                updateState { copy(nroCEC = it.nroCEC, dateHourCEC = it.dateHourCEC) }
            }
            when (check) {
                CheckCart.OK -> Unit
                CheckCart.INVALID -> {
                    updateState { withFailure(Errors.INVALID) }
                    return@launch
                }
                CheckCart.PRE_CEC_EXISTENT -> {
                    updateState { withFailure(Errors.PRE_CEC_EXISTENT) }
                    return@launch
                }
                CheckCart.PENDING_WEIGHING -> {
                    updateState { withFailure(Errors.PENDING_WEIGHING) }
                    return@launch
                }
            }
            if(checkRepeatedCart(state.text, state.pos).getOrThrow()) {
                updateState { withFailure(Errors.CART_REPEATED) }
                return@launch
            }
            if(checkInvertedCart(state.text, state.pos, typeTruck).getOrThrow()){
                updateState { withFailure(Errors.INVERTED_CART) }
                return@launch
            }
            setNroCart(state.text, state.pos).getOrThrow()
            val finish = qtdLimitCart().getOrThrow()
            if(finish == state.pos) return@runCatching true
            false
        }
            .onSuccess {
                updateState { copy(status = status.copy(flagAccess = it, flagProgress = false)) }
                if(!it) get(pos = state.pos + 1).join()
            }
            .onFailureUpdate(::updateState)
    }
}
