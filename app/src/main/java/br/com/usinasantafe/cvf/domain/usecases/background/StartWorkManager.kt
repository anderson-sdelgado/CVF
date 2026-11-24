package br.com.usinasantafe.cvf.domain.usecases.background

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import br.com.usinasantafe.cvf.domain.usecases.config.SetStatusSend
import br.com.usinasantafe.cvf.lib.StatusSend
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import br.com.usinasantafe.cvf.utils.handleFailure
import java.util.concurrent.TimeUnit
import javax.inject.Inject

interface StartWorkManager {
    suspend operator fun invoke()
}

class IStartWorkManager @Inject constructor(
    private val workManager: WorkManager,
    private val setStatusSend: SetStatusSend
): StartWorkManager {

    override suspend fun invoke() {
        setStatusSend(StatusSend.SEND).onFailure { handleFailure(it, getClassAndMethod()) }
        val constraints = Constraints
            .Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val workRequest =
            PeriodicWorkRequestBuilder<ProcessWorkManager>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.LINEAR, 2, TimeUnit.MINUTES)
            .build()
        workManager.enqueueUniquePeriodicWork(
            "WORK-MANAGER-CVF",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }

}