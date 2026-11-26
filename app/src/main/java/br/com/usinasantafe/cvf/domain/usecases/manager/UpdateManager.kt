package br.com.usinasantafe.cvf.domain.usecases.manager

import br.com.usinasantafe.cvf.domain.entities.stable.Front
import br.com.usinasantafe.cvf.domain.entities.stable.Release
import br.com.usinasantafe.cvf.domain.entities.variable.Manager
import br.com.usinasantafe.cvf.domain.repositories.stable.FrontRepository
import br.com.usinasantafe.cvf.domain.repositories.stable.ReleaseRepository
import br.com.usinasantafe.cvf.domain.repositories.variable.ConfigRepository
import br.com.usinasantafe.cvf.domain.repositories.variable.ManagerRepository
import br.com.usinasantafe.cvf.domain.usecases.background.StartWorkManager
import br.com.usinasantafe.cvf.lib.StatusSend
import br.com.usinasantafe.cvf.lib.TypeInput
import br.com.usinasantafe.cvf.utils.call
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import com.google.gson.Gson
import javax.inject.Inject
import kotlin.collections.get

interface UpdateManager {
    suspend operator fun invoke(managerJson: String, frontJson: String, releaseJson: String): Result<Unit>
}

class IUpdateManager @Inject constructor(
    private val managerRepository: ManagerRepository,
    private val frontRepository: FrontRepository,
    private val releaseRepository: ReleaseRepository,
    private val configRepository: ConfigRepository,
    private val startWorkManager: StartWorkManager,
): UpdateManager {

    override suspend fun invoke(managerJson: String, frontJson: String, releaseJson: String): Result<Unit> =
        call(getClassAndMethod()) {
            val gson = Gson()

            val frontEntity = gson.fromJson(frontJson, Front::class.java)
            frontRepository.add(frontEntity).getOrThrow()

            val releaseEntity = gson.fromJson(releaseJson, Release::class.java)
            releaseRepository.add(releaseEntity).getOrThrow()

            val managerMap = gson.fromJson(managerJson, Map::class.java)
            val idFront = managerMap["idFront"]?.toString()?.toDoubleOrNull()?.toInt() ?: 0
            val idRelease = managerMap["idRelease"]?.toString()?.toDoubleOrNull()?.toInt() ?: 0
            val qtdLimitCart = managerMap["qtdLimitCart"]?.toString()?.toDoubleOrNull()?.toInt() ?: 0
            val typeInputInt = managerMap["typeInput"]?.toString()?.toDoubleOrNull()?.toInt() ?: 0
            val entity = Manager(idRelease, idFront, qtdLimitCart, StatusSend.SENT)
            managerRepository.save(entity).getOrThrow()

            val typeInput = if(typeInputInt == 1) TypeInput.TYPING else TypeInput.READER
            configRepository.setTypeInput(typeInput).getOrThrow()
            configRepository.setDateHourPush().getOrThrow()

            startWorkManager()
        }

}