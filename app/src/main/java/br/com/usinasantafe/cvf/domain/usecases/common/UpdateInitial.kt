package br.com.usinasantafe.cvf.domain.usecases.common

import br.com.usinasantafe.cvf.domain.entities.variable.Config
import br.com.usinasantafe.cvf.domain.repositories.variable.ConfigRepository
import br.com.usinasantafe.cvf.domain.repositories.variable.ManagerRepository
import br.com.usinasantafe.cvf.lib.Errors
import br.com.usinasantafe.cvf.lib.LevelUpdate
import br.com.usinasantafe.cvf.lib.StatusSend
import br.com.usinasantafe.cvf.utils.UiStatusStateUpdate
import br.com.usinasantafe.cvf.utils.emitProgress
import br.com.usinasantafe.cvf.utils.flowCallUpdate
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import br.com.usinasantafe.cvf.utils.required
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

interface UpdateInitial {
    suspend operator fun invoke(
        token: String,
        password: String,
        version: String,
        sizeAll: Float = 3f,
        count: Float = 1f
    ): Flow<UiStatusStateUpdate>
}

class IUpdateInitial @Inject constructor(
    private val configRepository: ConfigRepository,
    private val managerRepository: ManagerRepository,
    private val location: Location
): UpdateInitial {

    override suspend fun invoke(
        token: String,
        password: String,
        version: String,
        sizeAll: Float,
        count: Float
    ): Flow<UiStatusStateUpdate> = flow {
        flowCallUpdate(getClassAndMethod(), Errors.TOKEN) {

            emitProgress(count, sizeAll, LevelUpdate.GET_TOKEN)

            val location = location().getOrThrow()
            val entity = Config()
            entity.token = token
            entity.password = password
            entity.version = version
            entity.latitude = location?.latitude
            entity.longitude = location?.longitude
            val entityServ = configRepository.initialSend(entity).getOrThrow()

            emitProgress(count, sizeAll, LevelUpdate.SAVE_TOKEN)
            entityServ.version = version
            configRepository.save(entityServ).getOrThrow()
            val entityManager = entityServ::manager.required()
            entityManager.statusSend = StatusSend.SENT
            managerRepository.save(entityServ::manager.required()).getOrThrow()

            emitProgress(count, sizeAll, LevelUpdate.FINISH_UPDATE_INITIAL)

        }
    }

}