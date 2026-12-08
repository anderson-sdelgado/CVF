package br.com.usinasantafe.cvf.presenter.view.note.driver

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.usinasantafe.cvf.R
import br.com.usinasantafe.cvf.lib.Errors
import br.com.usinasantafe.cvf.lib.OptionMenu
import br.com.usinasantafe.cvf.lib.StatusSend
import br.com.usinasantafe.cvf.lib.TypeButton
import br.com.usinasantafe.cvf.presenter.theme.AlertDialogCheckDesign
import br.com.usinasantafe.cvf.presenter.theme.AlertDialogProgressIndeterminateDesign
import br.com.usinasantafe.cvf.presenter.theme.CVFTheme
import br.com.usinasantafe.cvf.presenter.theme.MsgUpdate
import br.com.usinasantafe.cvf.presenter.theme.TextFieldDesign
import br.com.usinasantafe.cvf.presenter.theme.TitleDesign
import br.com.usinasantafe.cvf.presenter.theme.topBar
import br.com.usinasantafe.cvf.presenter.theme.ButtonsGenericNumeric
import br.com.usinasantafe.cvf.utils.UiStatusStateUpdate
import br.com.usinasantafe.cvf.lib.TypeInput
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.runtime.DisposableEffect

@Composable
fun DriverScreen(
    viewModel: DriverViewModel = hiltViewModel(),
    onNavPassword: (OptionMenu) -> Unit,
    onNavTruck: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DisposableEffect(context, uiState.typeInput) {
        if (uiState.typeInput == TypeInput.READER) {
            val filter = IntentFilter("com.android.server.scannerservice.broadcast")
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(c: Context?, intent: Intent?) {
                    if (intent?.action == "com.android.server.scannerservice.broadcast") {
                        val scanned = intent.getStringExtra("scannerdata")
                            ?: intent.getStringExtra("barcode")
                            ?: intent.getByteArrayExtra("barcode")?.let { String(it) }

                        if (!scanned.isNullOrEmpty()) {
                            viewModel.onBarCodeScanned(scanned)
                        }
                    }
                }
            }

            ContextCompat.registerReceiver(
                context,
                receiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )

            onDispose {
                context.unregisterReceiver(receiver)
            }
        } else {
            onDispose {}
        }
    }

    CVFTheme {

        LaunchedEffect(Unit) {
            viewModel.recover()
        }

        DriverContent(
            statusSend = uiState.statusSend,
            flagCheckDialog = uiState.flagCheckDialog,
            onCheckDialog = viewModel::onCheckDialog,
            delete = viewModel::delete,
            recover = viewModel::recover,
            flagMenu = uiState.flagMenu,
            optionMenu = uiState.optionMenu,
            onOptionMenu = viewModel::onOptionMenu,
            descRelease = uiState.descRelease,
            text = uiState.text,
            typeInput = uiState.typeInput,
            onTextField = viewModel::onTextField,
            onCloseDialog = viewModel::onCloseDialog,
            status = uiState.status,
            onNavPassword = onNavPassword,
            onNavTruck = onNavTruck,
        )
    }
}

@Composable
fun DriverContent(
    statusSend: StatusSend,
    flagCheckDialog: Boolean,
    onCheckDialog: (Boolean) -> Unit,
    delete: () -> Unit,
    recover: () -> Unit,
    flagMenu: Boolean,
    optionMenu: OptionMenu,
    onOptionMenu: (OptionMenu) -> Unit,
    descRelease: String,
    text: String,
    typeInput: TypeInput,
    onTextField: (String, TypeButton) -> Unit,
    onCloseDialog: () -> Unit,
    status: UiStatusStateUpdate,
    onNavPassword: (OptionMenu) -> Unit,
    onNavTruck: () -> Unit,
    modifier: Modifier = Modifier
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
                    id = R.string.text_driver
                )
            )
            TextFieldDesign(
                value = text
            )
            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            ButtonsGenericNumeric(
                onTextField = onTextField,
                flagReturn = false,
                enabled = typeInput == TypeInput.TYPING
            )
            BackHandler {}

            if (status.flagDialog) {
                MsgUpdate(status = status, onClickOk = onCloseDialog, stringResource(id = R.string.text_driver))
            }

            if (status.flagProgress) {
                AlertDialogProgressIndeterminateDesign(
                    stringResource(
                        id = R.string.text_msg_check_data, stringResource(R.string.text_driver)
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
            onNavTruck()
        }
    }

    LaunchedEffect(flagMenu) {
        if(flagMenu) {
            when(optionMenu){
                OptionMenu.DELETE -> recover()
                else -> onNavPassword(optionMenu)
            }
        }
    }

}

@Preview(showBackground = true)
@Composable
fun DriverPagePreview() {
    CVFTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            DriverContent(
                statusSend = StatusSend.SEND,
                flagCheckDialog = false,
                onCheckDialog = {},
                delete = {},
                recover = {},
                flagMenu = false,
                optionMenu = OptionMenu.DELETE,
                typeInput = TypeInput.TYPING,
                onOptionMenu = {},
                descRelease = "LIBERAÇÃO: 3\nO.S.: 3\nPROPRIEDADE: Test3",
                text = "",
                onTextField = { _, _ -> },
                onCloseDialog = {},
                status = UiStatusStateUpdate(),
                onNavPassword = {},
                onNavTruck = {},
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DriverPagePreviewProgress() {
    CVFTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            DriverContent(
                statusSend = StatusSend.SENDING,
                flagCheckDialog = false,
                onCheckDialog = {},
                delete = {},
                recover = {},
                flagMenu = false,
                optionMenu = OptionMenu.DELETE,
                typeInput = TypeInput.TYPING,
                onOptionMenu = {},
                descRelease = "LIBERAÇÃO: 3\nO.S.: 3\nPROPRIEDADE: Test3",
                text = "",
                onTextField = { _, _ -> },
                onCloseDialog = {},
                status = UiStatusStateUpdate(
                    flagProgress = true
                ),
                onNavPassword = {},
                onNavTruck = {},
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DriverPagePreviewFailure() {
    CVFTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            DriverContent(
                statusSend = StatusSend.SENT,
                flagCheckDialog = false,
                onCheckDialog = {},
                delete = {},
                recover = {},
                flagMenu = false,
                optionMenu = OptionMenu.DELETE,
                typeInput = TypeInput.TYPING,
                onOptionMenu = {},
                descRelease = "LIBERAÇÃO: 3\nO.S.: 3\nPROPRIEDADE: Test3",
                text = "",
                onTextField = { _, _ -> },
                onCloseDialog = {},
                status = UiStatusStateUpdate(
                    flagDialog = true,
                    flagFailure = true,
                    failure = "Failure",
                    errors = Errors.EXCEPTION
                ),
                onNavPassword = {},
                onNavTruck = {},
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DriverPagePreviewCheck() {
    CVFTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            DriverContent(
                statusSend = StatusSend.STARTED,
                flagCheckDialog = true,
                onCheckDialog = {},
                delete = {},
                recover = {},
                flagMenu = false,
                optionMenu = OptionMenu.DELETE,
                typeInput = TypeInput.TYPING,
                onOptionMenu = {},
                descRelease = "LIBERAÇÃO: 3\nO.S.: 3\nPROPRIEDADE: Test3",
                text = "",
                onTextField = { _, _ -> },
                onCloseDialog = {},
                status = UiStatusStateUpdate(),
                onNavPassword = {},
                onNavTruck = {},
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}