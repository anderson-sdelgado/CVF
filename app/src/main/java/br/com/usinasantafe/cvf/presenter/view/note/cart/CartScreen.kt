package br.com.usinasantafe.cvf.presenter.view.note.cart

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.usinasantafe.cvf.R
import br.com.usinasantafe.cvf.lib.OptionMenu
import br.com.usinasantafe.cvf.lib.StatusSend
import br.com.usinasantafe.cvf.lib.TypeButton
import br.com.usinasantafe.cvf.lib.TypeInput
import br.com.usinasantafe.cvf.lib.read.UhfManager
import br.com.usinasantafe.cvf.presenter.theme.AlertDialogCheckDesign
import br.com.usinasantafe.cvf.presenter.theme.AlertDialogProgressIndeterminateDesign
import br.com.usinasantafe.cvf.presenter.theme.CVFTheme
import br.com.usinasantafe.cvf.presenter.theme.MsgUpdate
import br.com.usinasantafe.cvf.presenter.theme.TextFieldDesign
import br.com.usinasantafe.cvf.presenter.theme.TitleDesign
import br.com.usinasantafe.cvf.presenter.theme.topBar
import br.com.usinasantafe.cvf.presenter.theme.ButtonsGenericNumeric
import br.com.usinasantafe.cvf.utils.UiStatusStateUpdate
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun CartScreen(
    viewModel: CartViewModel = hiltViewModel(),
    onNavReview: () -> Unit,
    onNavDriver: () -> Unit,
    onNavTruck: () -> Unit,
    onNavPassword: (OptionMenu, Int) -> Unit,
    uhfManager: UhfManager? = null,
    triggerEvent: StateFlow<Long>? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var uhfReading by remember { mutableStateOf(false) }

    LaunchedEffect(uhfManager, triggerEvent, uiState.typeInput) {
        if (uiState.typeInput != TypeInput.READER) return@LaunchedEffect
        val trigger = triggerEvent ?: return@LaunchedEffect
        val manager = uhfManager ?: return@LaunchedEffect
        val readerScope = this
        var lastEvent = trigger.value
        trigger.collect { event ->
            if (event == lastEvent) return@collect
            lastEvent = event
            if (uhfReading) return@collect

            uhfReading = true
            readerScope.launch {
                try {
                    manager.readSingleTag()?.getEpc()
                        ?.takeIf { it.isNotBlank() }
                        ?.let(viewModel::onTagScanned)
                } finally {
                    uhfReading = false
                }
            }
        }
    }

    CVFTheme {

        LaunchedEffect(Unit) {
            viewModel.recoverData()
        }

        CartContent(
            statusSend = uiState.statusSend,
            flagCheckDialog = uiState.flagCheckDialog,
            onCheckDialog = viewModel::onCheckDialog,
            delete = viewModel::delete,
            posCart = uiState.pos,
            flagMenu = uiState.flagMenu,
            optionMenu = uiState.optionMenu,
            onOptionMenu = viewModel::onOptionMenu,
            descRelease = uiState.descRelease,
            text = uiState.text,
            nroCEC = uiState.nroCEC,
            dateHourCEC = uiState.dateHourCEC,
            typeInput = uiState.typeInput,
            flagReturn = uiState.flagReturn,
            onTextField = viewModel::onTextField,
            onCloseDialog = viewModel::onCloseDialog,
            status = uiState.status,
            uhfStatus = if (uhfManager == null || uiState.typeInput != TypeInput.READER) null else if (uhfReading) stringResource(id = R.string.text_reading_UHF) else stringResource(id = R.string.text_read_UHF),
            onNavReview = onNavReview,
            onNavDriver = onNavDriver,
            onNavTruck = onNavTruck,
            onNavPassword = onNavPassword
        )
    }
}

@Composable
fun CartContent(
    statusSend: StatusSend,
    flagCheckDialog: Boolean,
    onCheckDialog: (Boolean) -> Unit,
    delete: () -> Unit,
    posCart: Int,
    flagMenu: Boolean,
    optionMenu: OptionMenu,
    onOptionMenu: (OptionMenu) -> Unit,
    descRelease: String,
    text: String,
    nroCEC: String,
    dateHourCEC: String,
    typeInput: TypeInput,
    flagReturn: Boolean,
    onTextField: (String, TypeButton) -> Unit,
    onCloseDialog: () -> Unit,
    status: UiStatusStateUpdate,
    onNavReview: () -> Unit,
    onNavDriver: () -> Unit,
    onNavTruck: () -> Unit,
    onNavPassword: (OptionMenu, Int) -> Unit,
    modifier: Modifier = Modifier,
    uhfStatus: String? = null
) {
    Scaffold(
        topBar = topBar(
            title = descRelease,
            onOptionMenu = onOptionMenu,
            statusSend = statusSend
        ),
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            TitleDesign(
                text = stringResource(
                    id = R.string.text_cart, posCart
                )
            )
            TextFieldDesign(
                value = text
            )
            uhfStatus?.let { Text(text = it) }
            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                ButtonsGenericNumeric(
                    onTextField = onTextField,
                    flagReturn = true,
                    enabled = typeInput == TypeInput.TYPING
                )
            }
            BackHandler {}

            if (status.flagDialog) {
                MsgUpdate(
                    status = status,
                    onClickOk = onCloseDialog,
                    stringResource(id = R.string.text_cart, posCart), text, nroCEC, dateHourCEC
                )
            }

            if (status.flagProgress) {
                AlertDialogProgressIndeterminateDesign(
                    stringResource(
                        id = R.string.text_msg_check_data, stringResource(id = R.string.text_truck)
                    )
                )
            }

            if(flagCheckDialog){
                AlertDialogCheckDesign(
                    text = stringResource(id = R.string.text_msg_delete),
                    onClickDismiss = { onCheckDialog(false) },
                    onClickYes = delete
                )
            }

        }
    }

    LaunchedEffect(status.flagAccess) {
        if(status.flagAccess) {
            onNavReview()
        }
    }

    LaunchedEffect(flagMenu) {
        if(flagMenu) {
            when(optionMenu){
                OptionMenu.DELETE -> onNavDriver()
                else -> onNavPassword(optionMenu, posCart)
            }
        }
    }

    LaunchedEffect(flagReturn) {
        if (flagReturn) {
            onNavTruck()
        }
    }

}

@Preview(showBackground = true)
@Composable
fun CartPagePreview() {
    CVFTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            CartContent(
                statusSend = StatusSend.STARTED,
                flagCheckDialog = false,
                onCheckDialog = {},
                delete = {},
                posCart = 2,
                flagMenu = false,
                optionMenu = OptionMenu.DELETE,
                onOptionMenu = {},
                descRelease = "LIBERAÇÃO: 3\nO.S.: 3\nPROPRIEDADE: Test3",
                text = "",
                nroCEC = "",
                dateHourCEC = "",
                typeInput = TypeInput.TYPING,
                flagReturn = false,
                onTextField = { _, _ -> },
                onCloseDialog = {},
                status = UiStatusStateUpdate(),
                onNavReview = {},
                onNavDriver = {},
                onNavTruck = {},
                onNavPassword = { _, _ -> },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
