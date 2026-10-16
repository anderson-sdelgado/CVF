package br.com.usinasantafe.cvf.domain.usecases.note

import br.com.usinasantafe.cvf.domain.repositories.stable.EquipRepository
import br.com.usinasantafe.cvf.domain.repositories.stable.FrontRepository
import br.com.usinasantafe.cvf.domain.repositories.stable.ReleaseRepository
import br.com.usinasantafe.cvf.domain.repositories.variable.ManagerRepository
import br.com.usinasantafe.cvf.domain.repositories.variable.NoteRepository
import br.com.usinasantafe.cvf.domain.usecases.common.Token
import br.com.usinasantafe.cvf.lib.CheckTruck
import br.com.usinasantafe.cvf.utils.CheckNetwork
import br.com.usinasantafe.cvf.utils.ERROR_STRING_TO_INT
import br.com.usinasantafe.cvf.utils.NO_CONNECTION
import br.com.usinasantafe.cvf.utils.call
import br.com.usinasantafe.cvf.utils.dateFiveTeenMinutesAgo
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import br.com.usinasantafe.cvf.utils.handleFailure
import br.com.usinasantafe.cvf.utils.required
import br.com.usinasantafe.cvf.utils.tryCatch
import java.net.SocketTimeoutException
import java.util.Date
import javax.inject.Inject

interface CheckNroTruck {
    suspend operator fun invoke(text: String): Result<CheckTruck>
}

class ICheckNroTruck @Inject constructor(
    private val token: Token,
    private val checkNetwork: CheckNetwork,
    private val equipRepository: EquipRepository,
    private val managerRepository: ManagerRepository,
    private val noteRepository: NoteRepository
): CheckNroTruck {

    override suspend fun invoke(text: String): Result<CheckTruck> =
        call(getClassAndMethod()) {
            val nro = tryCatch(ERROR_STRING_TO_INT) { text.toInt() }

            if (!checkNetwork.isConnected()) {
                handleFailure(NO_CONNECTION, getClassAndMethod())
                val check = equipRepository.checkNroTruck(nro).getOrThrow()
                if(check) CheckTruck.OK else CheckTruck.INVALID
            }

            val token = token().getOrThrow()
            val idFront = managerRepository.getIdFront().getOrThrow().required("idFront")
            val idRelease = managerRepository.getIdRelease().getOrThrow().required("idRelease")
            return@call equipRepository.checkNroTruck(token, nro, idFront).fold(
                onSuccess = { entity ->
                    when {
                        entity.id == 0 -> CheckTruck.INVALID
                        entity::flagPreCEC.required() -> CheckTruck.PRE_CEC_EXISTENT
                        ((entity.idFront == null) || (entity.idRelease == null)) -> CheckTruck.RELEASE_AND_FRONT_INVALID
                        ((idFront != entity.idFront) || (idRelease != entity.idRelease)) -> CheckTruck.RELEASE_AND_FRONT_INVALID
                        else -> {
                            val dateHourExitMill = entity::dateHourExitMill.required()
                            val dateHourArrivalField = entity::dateHourArrivalField.required()
                            noteRepository.setDate(dateHourExitMill, dateHourArrivalField)
                                .getOrThrow()
                            CheckTruck.OK
                        }
                    }
                },
                onFailure = { throwable ->
                    if(throwable.cause is SocketTimeoutException) {
                        handleFailure(throwable, getClassAndMethod())
                        val check = equipRepository.checkNroTruck(nro).getOrThrow()
                        return@fold if(check) CheckTruck.OK else CheckTruck.INVALID
                    }
                    throw throwable
                }
            )
        }

}