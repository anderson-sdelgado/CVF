package br.com.usinasantafe.cvf.presenter

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.usinasantafe.cvf.presenter.navigation.NavigationGraph
import br.com.usinasantafe.cvf.lib.read.UhfManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

import br.com.usinasantafe.cvf.utils.getClassAndMethod
import br.com.usinasantafe.cvf.utils.handleFailure

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val triggerEvent =
        MutableStateFlow(0L)

    private val uhfManager =
        UhfManager()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NavigationGraph(
                uhfManager = uhfManager,
                triggerEvent = triggerEvent
            )
        }
    }


    override fun onKeyDown(
        keyCode: Int,
        event: KeyEvent?
    ): Boolean {

        if (isUhfTriggerKey(keyCode)) {
            if (event?.repeatCount == 0) {
                triggerEvent.value += 1
            }
            return true
        }

        return super.onKeyDown(
            keyCode,
            event
        )
    }

    override fun onKeyUp(
        keyCode: Int,
        event: KeyEvent?
    ): Boolean {

        return isUhfTriggerKey(keyCode) || super.onKeyUp(
            keyCode,
            event
        )
    }

    private fun isUhfTriggerKey(
        keyCode: Int
    ): Boolean {
        return keyCode == 142
    }

    override fun onDestroy() {
        super.onDestroy()
        runBlocking {
            withContext(NonCancellable) {
                try {
                    uhfManager.stopInventory()
                    uhfManager.close()
                } catch (e: Exception) {
                    handleFailure(e, getClassAndMethod())
                }
            }
        }
    }
}
