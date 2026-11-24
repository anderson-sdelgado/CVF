package br.com.usinasantafe.cvf.infra.models.retrofit.variable

import br.com.usinasantafe.cvf.domain.entities.variable.Manager
import br.com.usinasantafe.cvf.infra.models.sharedpreferences.ManagerSharedPreferencesModel
import br.com.usinasantafe.cvf.utils.required

data class ManagerRetrofitModelOutput(
    val idRelease: Int,
    val idFront: Int,
    val qtdLimitCart: Int,
    val idServ: Int
)

data class ManagerRetrofitModelInput(
    val status: String,
    val idServ: Int?,
    val failure: String?
)

data class ManagerRetrofitModel(
    val idRelease: Int,
    val idFront: Int,
    val qtdLimitCart: Int
)

fun Manager.entityToSharedPreferencesModel(): ManagerSharedPreferencesModel {
    return ManagerSharedPreferencesModel(
        idRelease = ::idRelease.required(),
        idFront = ::idFront.required(),
        qtdLimitCart = ::qtdLimitCart.required(),
    )
}

fun ManagerRetrofitModel.retrofitModelToEntity(): Manager {
    return Manager(
        idRelease = ::idRelease.required(),
        idFront = ::idFront.required(),
        qtdLimitCart = ::qtdLimitCart.required(),
    )
}

fun ManagerSharedPreferencesModel.sharedPreferencesModelToRetrofitModel(
    idServ: Int
): ManagerRetrofitModelOutput {
    return ManagerRetrofitModelOutput(
        idRelease = ::idRelease.required(),
        idFront = ::idFront.required(),
        qtdLimitCart = ::qtdLimitCart.required(),
        idServ = idServ,
    )
}