package br.com.usinasantafe.cvf

import android.app.Application
import android.content.Context
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import br.com.usinasantafe.cvf.domain.usecases.config.SetTokenFCM
import br.com.usinasantafe.cvf.lib.BASE_DB
import br.com.usinasantafe.cvf.lib.BASE_SHARED_PREFERENCES
import br.com.usinasantafe.cvf.utils.FileLoggingTree
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import br.com.usinasantafe.cvf.utils.handleFailure
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import androidx.core.content.edit

@Suppress("DEPRECATION")
@HiltAndroidApp
class CVF: Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var setTokenFCM: SetTokenFCM

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    override fun onCreate() {
        super.onCreate()

        Timber.plant(FileLoggingTree(this))

        val prefsVersion = getSharedPreferences("app_version_prefs", MODE_PRIVATE)
        val lastVersionCode = prefsVersion.getInt("last_version_code", -1)
        val currentVersionCode = BuildConfig.VERSION_CODE

        if (lastVersionCode != currentVersionCode) {
            getSharedPreferences(BASE_SHARED_PREFERENCES, MODE_PRIVATE).edit { clear() }
            deleteDatabase(BASE_DB)
            prefsVersion.edit { putInt("last_version_code", currentVersionCode) }
        }

        FirebaseMessaging.getInstance().getToken().addOnCompleteListener { task ->
            if (!task.isSuccessful) { return@addOnCompleteListener }
            val token = task.result
            scope.launch {
                try {
                    setTokenFCM(token).getOrThrow()
                } catch (e: Exception) {
                    handleFailure(e, getClassAndMethod())
                }
            }
        }

    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

}