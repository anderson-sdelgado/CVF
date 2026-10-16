package br.com.usinasantafe.cvf.domain.usecases.note

import br.com.usinasantafe.cvf.domain.repositories.stable.EquipRepository
import br.com.usinasantafe.cvf.domain.usecases.common.Token
import br.com.usinasantafe.cvf.lib.CheckCart
import br.com.usinasantafe.cvf.lib.CheckTruck
import br.com.usinasantafe.cvf.presenter.model.CECModel
import br.com.usinasantafe.cvf.utils.CheckNetwork
import br.com.usinasantafe.cvf.utils.ERROR_STRING_TO_INT
import br.com.usinasantafe.cvf.utils.NO_CONNECTION
import br.com.usinasantafe.cvf.utils.call
import br.com.usinasantafe.cvf.utils.dateToString
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import br.com.usinasantafe.cvf.utils.handleFailure
import br.com.usinasantafe.cvf.utils.required
import br.com.usinasantafe.cvf.utils.tryCatch
import java.net.SocketTimeoutException
import javax.inject.Inject

interface CheckNroCart {
    suspend operator fun invoke(text: String, pos: Int): Result<Pair<CheckCart, CECModel?>>
}

class ICheckNroCart @Inject constructor(
    private val token: Token,
    private val checkNetwork: CheckNetwork,
    private val equipRepository: EquipRepository
): CheckNroCart {

    override suspend fun invoke(text: String, pos: Int): Result<Pair<CheckCart, CECModel?>> =
        call(getClassAndMethod()) {
            val nro = tryCatch(ERROR_STRING_TO_INT) { text.toInt() }

            fun resolveCartCheck(check: Boolean): Pair<CheckCart, CECModel?> =
                Pair(if (check) CheckCart.OK else CheckCart.INVALID, null)

            if (!checkNetwork.isConnected()) {
                handleFailure(NO_CONNECTION, getClassAndMethod())
                val check = equipRepository.checkNroCart(nro, pos).getOrThrow()
                return@call resolveCartCheck(check)
            }

            val authToken = token().getOrThrow()
            equipRepository.checkNroCart(authToken, nro).fold(
                onSuccess = { entity ->
                    when {
                        entity.id == 0 -> Pair(CheckCart.INVALID, null)
                        entity::flagPreCEC.required() -> Pair(CheckCart.PRE_CEC_EXISTENT, null)
                        entity.nroCEC != null -> {
                            val model = CECModel(
                                entity.nroCEC.toString(),
                                entity::dateHourCEC.required().dateToString()
                            )
                            Pair(CheckCart.PENDING_WEIGHING, model)
                        }
                        else -> Pair(CheckCart.OK, null)
                    }
                },
                onFailure = { throwable ->
                    if (throwable.cause is SocketTimeoutException) {
                        handleFailure(throwable, getClassAndMethod())
                        val check = equipRepository.checkNroCart(nro, pos).getOrThrow()
                        resolveCartCheck(check)
                    } else {
                        throw throwable
                    }
                }
            )
        }

}