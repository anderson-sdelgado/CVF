package br.com.usinasantafe.cvf.presenter.model

import br.com.usinasantafe.cvf.domain.entities.variable.Config
import br.com.usinasantafe.cvf.lib.TypeInput
import br.com.usinasantafe.cvf.utils.required

data class ConfigScreenModel(
    val number: String,
    val password: String,
    val typeInput: TypeInput = TypeInput.TYPING
)

fun Config.toConfigModel(): ConfigScreenModel {
    return with(this){
        ConfigScreenModel(
            number = this.number?.toString() ?: "",
            password = this.password ?: "",
            typeInput = this.typeInput ?: TypeInput.TYPING
        )
    }
}
