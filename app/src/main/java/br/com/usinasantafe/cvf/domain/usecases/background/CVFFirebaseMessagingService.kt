package br.com.usinasantafe.cvf.domain.usecases.background

import android.util.Log
import br.com.usinasantafe.cvf.domain.usecases.config.SetTokenFCM
import br.com.usinasantafe.cvf.domain.usecases.manager.UpdateManager
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import br.com.usinasantafe.cvf.utils.handleFailure
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CVFFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var setTokenFCM: SetTokenFCM

    @Inject
    lateinit var updateManager: UpdateManager

    @Inject
    lateinit var startWorkManager: StartWorkManager

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    @Deprecated("Deprecated in Java")
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        scope.launch { setTokenFCM(token).getOrThrow() }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        if (remoteMessage.data.isNotEmpty()) {
            if (remoteMessage.data["type"]?.equals("manager", ignoreCase = true) == true) {
                val dataJson = remoteMessage.data["data"] ?: return
                val gson = Gson()
                val typeToken = object : TypeToken<Map<String, Any>>() {}.type
                val dataMap: Map<String, Any> = gson.fromJson(dataJson, typeToken)

                val managerMap = dataMap["manager"] as? Map<*, *> ?: return
                val frontMap = dataMap["front"] as? Map<*, *> ?: return
                val releaseMap = dataMap["release"] as? Map<*, *> ?: return

                val managerJson = gson.toJson(managerMap)
                val frontJson = gson.toJson(frontMap)
                val releaseJson = gson.toJson(releaseMap)

                scope.launch {
                    try {
                        updateManager(managerJson, frontJson, releaseJson).getOrThrow()
                    } catch (e: Exception) {
                        handleFailure(e, getClassAndMethod())
                    }
                }
            } else {
                scope.launch {
                    startWorkManager()
                }
            }
        }
    }

    override fun onDestroy() {
        job.cancel()
        super.onDestroy()
    }
}
