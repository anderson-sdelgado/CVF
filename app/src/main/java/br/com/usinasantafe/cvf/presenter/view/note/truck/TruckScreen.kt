package br.com.usinasantafe.cvf.presenter.view.note.truck

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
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
import kotlin.Boolean

@Composable
fun TruckScreen(
    viewModel: TruckViewModel = hiltViewModel(),
    onNavPassword: (OptionMenu) -> Unit,
    onNavDriver: () -> Unit,
    onNavCart: () -> Unit,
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

        TruckContent(
            statusSend = uiState.statusSend,
            flagCheckDialog = uiState.flagCheckDialog,
            onCheckDialog = viewModel::onCheckDialog,
            delete = viewModel::delete,
            flagMenu = uiState.flagMenu,
            optionMenu = uiState.optionMenu,
            onOptionMenu = viewModel::onOptionMenu,
            descRelease = uiState.descRelease,
            text = uiState.text,
            typeInput = uiState.typeInput,
            flagReturn = uiState.flagReturn,
            onTextField = viewModel::onTextField,
            onCloseDialog = viewModel::onCloseDialog,
            status = uiState.status,
            uhfStatus = if (uhfManager == null || uiState.typeInput != TypeInput.READER) null else if (uhfReading) "Lendo tag UHF..." else "Pressione o gatilho UHF para ler",
            onNavPassword = onNavPassword,
            onNavDriver = onNavDriver,
            onNavCart = onNavCart
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TruckContent(
    statusSend: StatusSend,
    flagCheckDialog: Boolean,
    onCheckDialog: (Boolean) -> Unit,
    delete: () -> Unit,
    flagMenu: Boolean,
    optionMenu: OptionMenu,
    onOptionMenu: (OptionMenu) -> Unit,
    descRelease: String,
    text: String,
    typeInput: TypeInput,
    flagReturn: Boolean,
    onTextField: (String, TypeButton) -> Unit,
    onCloseDialog: () -> Unit,
    status: UiStatusStateUpdate,
    onNavPassword: (OptionMenu) -> Unit,
    onNavDriver: () -> Unit,
    onNavCart: () -> Unit,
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
                .fillMaxSize()
                .padding(innerPadding)
                .padding(8.dp)
        ) {
            TitleDesign(
                text = stringResource(
                    id = R.string.text_truck
                )
            )
            TextFieldDesign(
                value = text
            )
            uhfStatus?.let { Text(text = it) }
            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            ButtonsGenericNumeric(
                onTextField = onTextField,
                flagReturn = true,
                enabled = typeInput == TypeInput.TYPING
            )
            BackHandler {}

            if (status.flagDialog) {
                MsgUpdate(status = status, onClickOk = onCloseDialog, stringResource(id = R.string.text_truck))
            }

            if (status.flagProgress) {
                AlertDialogProgressIndeterminateDesign(
                    stringResource(
                        id = R.string.text_msg_check_data, stringResource(R.string.text_truck)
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
            onNavCart()
        }
    }

    LaunchedEffect(flagMenu) {
        if(flagMenu) {
            when(optionMenu){
                OptionMenu.DELETE -> onNavDriver()
                else -> onNavPassword(optionMenu)
            }
        }
    }

    LaunchedEffect(flagReturn) {
        if (flagReturn) {
            onNavDriver()
        }
    }

}

@Preview(showBackground = true)
@Composable
fun TruckPagePreview() {
    CVFTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            TruckContent(
                statusSend = StatusSend.STARTED,
                flagCheckDialog = false,
                onCheckDialog = {},
                delete = {},
                flagMenu = false,
                optionMenu = OptionMenu.DELETE,
                onOptionMenu = {},
                descRelease = "LIBERAÇÃO: 3\nO.S.: 3\nPROPRIEDADE: Test3",
                text = "",
                typeInput = TypeInput.TYPING,
                flagReturn = false,
                onTextField = { _, _ -> },
                onCloseDialog = {},
                status = UiStatusStateUpdate(),
                onNavPassword = {},
                onNavDriver = {},
                onNavCart = {},
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
