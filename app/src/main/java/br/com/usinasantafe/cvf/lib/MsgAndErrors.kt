package br.com.usinasantafe.cvf.lib

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import br.com.usinasantafe.cvf.R
import br.com.usinasantafe.cvf.utils.DEVICE_DEACTIVATED

@Composable
fun msg(levelUpdate: LevelUpdate?, failure: String, tableUpdate: String): String {
    return when(levelUpdate){
        LevelUpdate.RECOVERY -> stringResource(id = R.string.text_msg_recovery, tableUpdate)
        LevelUpdate.CLEAN -> stringResource(id = R.string.text_msg_clean, tableUpdate)
        LevelUpdate.SAVE -> stringResource(id = R.string.text_msg_save, tableUpdate)
        LevelUpdate.GET_TOKEN -> stringResource(id = R.string.text_msg_get_token)
        LevelUpdate.SAVE_TOKEN -> stringResource(id = R.string.text_msg_save_token)
        LevelUpdate.FINISH_UPDATE_INITIAL -> stringResource(id = R.string.text_msg_finish_update_initial)
        LevelUpdate.FINISH_UPDATE_COMPLETED -> stringResource(id = R.string.text_msg_finish_update_completed)
        LevelUpdate.CHECK_DATA -> stringResource(id = R.string.text_msg_check_data, tableUpdate)
        else -> failure
    }
}

@Composable
fun errors(errors: Errors, failure: String, vararg values: String): String {
    return when (errors) {
        Errors.FIELD_EMPTY -> {
            if(values.isNotEmpty()) return stringResource(
                id = R.string.text_field_empty,
                *values
            )
            stringResource(id = R.string.text_field_empty_config)
        }
        Errors.UPDATE -> stringResource(
            id = R.string.text_update_failure,
            failure
        )
        Errors.TOKEN -> {
            if (failure.contains(DEVICE_DEACTIVATED, ignoreCase = true))
                stringResource(id = R.string.text_device_deactivated)
            else
                stringResource(id = R.string.text_token_failure, failure)
        }
        Errors.INVALID -> {
            stringResource(
                id = R.string.text_input_data_invalid,
                *values
            )
        }
        Errors.NOT_SELECTION -> {
            stringResource(
                id = R.string.text_not_selection,
                *values
            )
        }
        Errors.PASSWORD_INVALID -> {
            stringResource(
                id = R.string.text_password_invalid
            )
        }
        Errors.RETURN_INVALID_FRONT -> {
            stringResource(
                id = R.string.text_return_invalid_front
            )
        }
        Errors.CART_REPEATED -> {
            stringResource(
                id = R.string.text_msg_cart_repeated,
                *values
            )
        }
        Errors.INVERTED_CART -> {
            stringResource(
                id = R.string.text_msg_cart_inverted
            )
        }
        Errors.RELEASE_AND_FRONT_INVALID -> {
            stringResource(
                id = R.string.text_invalid_front_release
            )
        }
        Errors.PRE_CEC_EXISTENT -> {
            stringResource(
                id = R.string.text_msg_pre_cec_existent,
                *values
            )
        }
        Errors.PENDING_WEIGHING -> {
            stringResource(
                id = R.string.text_msg_milling_weighing,
                *values
            )
        }
        Errors.TAG_INEXISTENT -> {
            stringResource(
                id = R.string.text_msg_tag_inexistent
            )
        }
        else -> stringResource(
            id = R.string.text_failure,
            failure
        )
    }
}