package br.com.usinasantafe.cvf.presenter.view.configuration.initial

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import br.com.usinasantafe.cav.utils.waitUntilTimeout
import br.com.usinasantafe.cvf.HiltTestActivity
import br.com.usinasantafe.cvf.di.provider.BaseUrlModuleTest
import br.com.usinasantafe.cvf.external.room.dao.stable.ColabDao
import br.com.usinasantafe.cvf.external.room.dao.stable.EquipDao
import br.com.usinasantafe.cvf.external.room.dao.stable.FrontDao
import br.com.usinasantafe.cvf.external.room.dao.stable.ReleaseDao
import br.com.usinasantafe.cvf.external.sharedPreferences.IManagerSharedPreferencesDatasource
import br.com.usinasantafe.cvf.infra.datasource.sharedpreferences.ConfigSharedPreferencesDatasource
import br.com.usinasantafe.cvf.lib.WEB_ALL_COLAB
import br.com.usinasantafe.cvf.lib.WEB_ALL_EQUIP
import br.com.usinasantafe.cvf.lib.WEB_ALL_FRONT
import br.com.usinasantafe.cvf.lib.WEB_ALL_RELEASE
import br.com.usinasantafe.cvf.lib.WEB_SAVE_INITIAL
import br.com.usinasantafe.cvf.utils.TestConfig
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes

@HiltAndroidTest
class InitialScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<HiltTestActivity>()

    @Inject
    lateinit var configSharedPreferencesDatasource: ConfigSharedPreferencesDatasource

    @Inject
    lateinit var managerSharedPreferencesDatasource: IManagerSharedPreferencesDatasource

    @Inject
    lateinit var colabDao: ColabDao

    @Inject
    lateinit var equipDao: EquipDao

    @Inject
    lateinit var frontDao: FrontDao

    @Inject
    lateinit var releaseDao: ReleaseDao

    @Before
    fun setup() {
        TestConfig.skipPermissionRequest = true
    }

    private fun inject() {
        hiltRule.inject()
        runBlocking {
            configSharedPreferencesDatasource.setTokenFCM("TOKEN_TEST")
        }
    }

    private val resultInitialFailure = """{"status": "success", "data": {"idServ": "1a", "number": 16997417840, "manager": {"idFront": 1, "idRelease": 2, "qtdLimitCart": 3}}}""".trimIndent()

    private val resultInitial = """
        {
            "status": "success",
            "data": {
                "idServ": 16,
                "number": 16997417840,
                "manager": {
                    "idFront": 1,
                    "idRelease": 2,
                    "qtdLimitCart": 3
                }
            }
        }
    """.trimIndent()

    private val resultColabFailure = """
        {
            "status": "success",
            "data": [
                {"reg":"19759a","name":"ANDERSON DA SILVA DELGADO"},
                {"reg":18017,"name":"RONALDO"}
            ]
        }
    """.trimIndent()

    private val resultColabRepeated = """
        {
            "status": "success",
            "data": [
                {"reg":19759,"name":"ANDERSON DA SILVA DELGADO"},
                {"reg":19759,"name":"ANDERSON DA SILVA DELGADO"}
            ]
        }
    """.trimIndent()

    private val resultColab = """
        {
            "status": "success",
            "data": [
                {"reg":19759,"name":"ANDERSON DA SILVA DELGADO"},
                {"reg":18017,"name":"RONALDO GOMES"}
            ]
        }
    """.trimIndent()

    private val resultEquipFailure = """
        {
            "status": "success",
            "data": [
                {"id":"1a","nro":1,"cdOperClass":1,"descOperClass":"Equip1","type":1},
                {"id":2,"nro":2,"cdOperClass":2,"descOperClass":"Equip2","type":1}
            ]
        }
    """.trimIndent()

    private val resultEquipRepeated = """
        {
            "status": "success",
            "data": [
                {"id":1,"nro":1,"cdOperClass":1,"descOperClass":"Equip1"},
                {"id":1,"nro":1,"cdOperClass":1,"descOperClass":"Equip1"}
            ]
        }
    """.trimIndent()

    private val resultEquip = """
        {
            "status": "success",
            "data": [
                {"id":1,"nro":1,"cdOperClass":1,"descOperClass":"Equip1"},
                {"id":2,"nro":2,"cdOperClass":2,"descOperClass":"Equip2"}
            ]
        }
    """.trimIndent()

    private val resultFrontFailure = """
        {
            "status": "success",
            "data": [
                {"id":"1a","cd":1,"description":"Front1"},
                {"id":2,"cd":2,"description":"Front2"}
            ]
        }
    """.trimIndent()

    private val resultFrontRepeated = """
        {
            "status": "success",
            "data": [
                {"id":1,"cd":1,"description":"Front1"},
                {"id":1,"cd":1,"description":"Front2"}
            ]
        }
    """.trimIndent()

    private val resultFront = """
        {
            "status": "success",
            "data": [
                {"id":1,"cd":1,"description":"Front1"},
                {"id":2,"cd":2,"description":"Front2"}
            ]
        }
    """.trimIndent()

    private val resultReleaseFailure = """
        {
            "status": "success",
            "data": [
              {"id":"1a","nroOS":1,"idPropAgr":1,"descPropAgr":"Release1","idFront":1},
              {"id":2,"nroOS":2,"idPropAgr":2,"descPropAgr":"Release2","idFront":2}
            ]
        }
    """.trimIndent()

    private val resultReleaseRepeated = """
        {
            "status": "success",
            "data": [
              {"id":1,"nroOS":1,"idPropAgr":1,"descPropAgr":"Release1","idFront":1},
              {"id":1,"nroOS":1,"idPropAgr":1,"descPropAgr":"Release1","idFront":1}
            ]
        }
    """.trimIndent()

    private val resultRelease = """
        {
            "status": "success",
            "data": [
              {"id":1,"nroOS":1,"idPropAgr":1,"descPropAgr":"Release1","idFront":1},
              {"id":2,"nroOS":2,"idPropAgr":2,"descPropAgr":"Release2","idFront":2}
            ]
        }
    """.trimIndent()

    private val dispatcherInitialFailure: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitialFailure)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody("")
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody("")
                "/$WEB_ALL_FRONT" -> MockResponse().setBody("")
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody("")
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    private val dispatcherColabFailure: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitial)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody(resultColabFailure)
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody("")
                "/$WEB_ALL_FRONT" -> MockResponse().setBody("")
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody("")
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    private val dispatcherColabRepeated: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitial)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody(resultColabRepeated)
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody("")
                "/$WEB_ALL_FRONT" -> MockResponse().setBody("")
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody("")
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    private val dispatcherColab: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitial)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody(resultColab)
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody("")
                "/$WEB_ALL_FRONT" -> MockResponse().setBody("")
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody("")
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    private val dispatcherEquipFailure: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitial)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody(resultColab)
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody(resultEquipFailure)
                "/$WEB_ALL_FRONT" -> MockResponse().setBody("")
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody("")
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    private val dispatcherEquipRepeated: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitial)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody(resultColab)
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody(resultEquipRepeated)
                "/$WEB_ALL_FRONT" -> MockResponse().setBody("")
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody("")
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    private val dispatcherEquip: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitial)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody(resultColab)
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody(resultEquip)
                "/$WEB_ALL_FRONT" -> MockResponse().setBody("")
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody("")
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    private val dispatcherFrontFailure: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitial)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody(resultColab)
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody(resultEquip)
                "/$WEB_ALL_FRONT" -> MockResponse().setBody(resultFrontFailure)
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody("")
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    private val dispatcherFrontRepeated: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitial)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody(resultColab)
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody(resultEquip)
                "/$WEB_ALL_FRONT" -> MockResponse().setBody(resultFrontRepeated)
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody("")
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    private val dispatcherFront: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitial)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody(resultColab)
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody(resultEquip)
                "/$WEB_ALL_FRONT" -> MockResponse().setBody(resultFront)
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody("")
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    private val dispatcherReleaseFailure: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitial)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody(resultColab)
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody(resultEquip)
                "/$WEB_ALL_FRONT" -> MockResponse().setBody(resultFront)
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody(resultReleaseFailure)
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    private val dispatcherReleaseRepeated: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitial)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody(resultColab)
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody(resultEquip)
                "/$WEB_ALL_FRONT" -> MockResponse().setBody(resultFront)
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody(resultReleaseRepeated)
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    private val dispatcherRelease: Dispatcher = object : Dispatcher() {
        @Throws(InterruptedException::class)
        override fun dispatch(request: RecordedRequest): MockResponse {
            return when (request.path) {
                "/$WEB_SAVE_INITIAL" -> MockResponse().setBody(resultInitial)
                "/$WEB_ALL_COLAB" -> MockResponse().setBody(resultColab)
                "/$WEB_ALL_EQUIP" -> MockResponse().setBody(resultEquip)
                "/$WEB_ALL_FRONT" -> MockResponse().setBody(resultFront)
                "/$WEB_ALL_RELEASE" -> MockResponse().setBody(resultRelease)
                else -> MockResponse().setResponseCode(404)
            }
        }
    }

    @Test
    fun check_open_screen() =
        runTest {
            inject()
            setContent()
            composeTestRule.waitUntilTimeout(20_000)
        }

    @Test
    fun verify_check_msg_all_field_empty() =
        runTest {
            inject()
            setContent()
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("CAMPO VAZIO! POR FAVOR, PREENCHA TODOS OS CAMPOS PARA DAR ANDAMENTO AO(S) APONTAMENTO(S).")
            composeTestRule.waitUntilTimeout(20_000)
        }

    @Test
    fun verify_check_msg_token_field_empty() =
        runTest {
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("CAMPO VAZIO! POR FAVOR, PREENCHA TODOS OS CAMPOS PARA DAR ANDAMENTO AO(S) APONTAMENTO(S).")
            composeTestRule.waitUntilTimeout(20_000)
        }

    @Test
    fun verify_check_msg_password_field_empty() =
        runTest {
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("CAMPO VAZIO! POR FAVOR, PREENCHA TODOS OS CAMPOS PARA DAR ANDAMENTO AO(S) APONTAMENTO(S).")
            composeTestRule.waitUntilTimeout(10_000)
        }

    @Test
    fun verify_check_open_screen_initial_and_service_without_connection() =
        runTest {
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE RECUPERACAO DE TOKEN! POR FAVOR ENTRE EM CONTATO COM TI. InitialViewModel.onAccess -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateInitial -> IConfigRepository.initialSend -> IConfigRetrofitDatasource.recoverInitial -> java.net.ConnectException: Failed to connect to localhost/127.0.0.1:8080")
            composeTestRule.waitUntilTimeout(10_000)
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_initial_incorrect() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherInitialFailure
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE RECUPERACAO DE TOKEN! POR FAVOR ENTRE EM CONTATO COM TI. InitialViewModel.onAccess -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateInitial -> IConfigRepository.initialSend -> IConfigRetrofitDatasource.recoverInitial -> com.google.gson.JsonSyntaxException: java.lang.NumberFormatException: For input string: \"1a\"")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_colab_incorrect() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherColabFailure
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE ATUALIZAÇÃO DE DADOS! POR FAVOR, ENTRE EM CONTATO COM TI. InitialViewModel.updateAllDatabase -> InitialViewModel.onAccess -> UiStatusStateUpdateKt.executeUpdateSteps -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateTableColab -> IColabRepository.listAll -> IColabRetrofitDatasource.listAll -> com.google.gson.JsonSyntaxException: java.lang.NumberFormatException: For input string: \"19759a\"")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_colab_repeated() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherColabRepeated
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE ATUALIZAÇÃO DE DADOS! POR FAVOR, ENTRE EM CONTATO COM TI. InitialViewModel.updateAllDatabase -> InitialViewModel.onAccess -> UiStatusStateUpdateKt.executeUpdateSteps -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateTableColab -> IColabRepository.addAll -> IColabRoomDatasource.addAll -> android.database.sqlite.SQLiteConstraintException: UNIQUE constraint failed: tb_colab.reg (code 1555 SQLITE_CONSTRAINT_PRIMARYKEY[1555])")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_colab_correct() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherColab
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE ATUALIZAÇÃO DE DADOS! POR FAVOR, ENTRE EM CONTATO COM TI. InitialViewModel.onSaveAndUpdate -> InitialViewModel.updateAllDatabase -> UiStatusStateUpdateKt.executeUpdateSteps -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateTableEquip -> IEquipRepository.listAll -> IEquipRetrofitDatasource.listAll -> java.io.EOFException: End of input at line 1 column 1 path \$")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_equip_incorrect() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherEquipFailure
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE ATUALIZAÇÃO DE DADOS! POR FAVOR, ENTRE EM CONTATO COM TI. InitialViewModel.onAccess -> InitialViewModel.updateAllDatabase -> UiStatusStateUpdateKt.executeUpdateSteps -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateTableEquip -> IEquipRepository.listAll -> IEquipRetrofitDatasource.listAll -> com.google.gson.JsonSyntaxException: java.lang.NumberFormatException: For input string: \"1a\"")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_equip_repeated() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherEquipRepeated
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE ATUALIZAÇÃO DE DADOS! POR FAVOR, ENTRE EM CONTATO COM TI. InitialViewModel.onAccess -> InitialViewModel.updateAllDatabase -> UiStatusStateUpdateKt.executeUpdateSteps -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateTableEquip -> IEquipRepository.addAll -> IEquipRoomDatasource.addAll -> android.database.sqlite.SQLiteConstraintException: UNIQUE constraint failed: tb_equip.id (code 1555 SQLITE_CONSTRAINT_PRIMARYKEY[1555])")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_equip_correct() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherEquip
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE ATUALIZAÇÃO DE DADOS! POR FAVOR, ENTRE EM CONTATO COM TI. InitialViewModel.onAccess -> InitialViewModel.updateAllDatabase -> UiStatusStateUpdateKt.executeUpdateSteps -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateTableFront -> IFrontRepository.listAll -> IFrontRetrofitDatasource.listAll -> java.io.EOFException: End of input at line 1 column 1 path \$")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_front_incorrect() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherFrontFailure
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE ATUALIZAÇÃO DE DADOS! POR FAVOR, ENTRE EM CONTATO COM TI. InitialViewModel.onAccess -> InitialViewModel.updateAllDatabase -> UiStatusStateUpdateKt.executeUpdateSteps -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateTableFront -> IFrontRepository.listAll -> IFrontRetrofitDatasource.listAll -> com.google.gson.JsonSyntaxException: java.lang.NumberFormatException: For input string: \"1a\"")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_front_repeated() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherFrontRepeated
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE ATUALIZAÇÃO DE DADOS! POR FAVOR, ENTRE EM CONTATO COM TI. InitialViewModel.onAccess -> InitialViewModel.updateAllDatabase -> UiStatusStateUpdateKt.executeUpdateSteps -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateTableFront -> IFrontRepository.addAll -> IFrontRoomDatasource.addAll -> android.database.sqlite.SQLiteConstraintException: UNIQUE constraint failed: tb_front.id (code 1555 SQLITE_CONSTRAINT_PRIMARYKEY[1555])")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_front_correct() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherFront
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE ATUALIZAÇÃO DE DADOS! POR FAVOR, ENTRE EM CONTATO COM TI. InitialViewModel.onAccess -> InitialViewModel.updateAllDatabase -> UiStatusStateUpdateKt.executeUpdateSteps -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateTableRelease -> IReleaseRepository.listAll -> IReleaseRetrofitDatasource.listAll -> java.io.EOFException: End of input at line 1 column 1 path \$")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_release_incorrect() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherReleaseFailure
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE ATUALIZAÇÃO DE DADOS! POR FAVOR, ENTRE EM CONTATO COM TI. InitialViewModel.onAccess -> InitialViewModel.updateAllDatabase -> UiStatusStateUpdateKt.executeUpdateSteps -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateTableRelease -> IReleaseRepository.listAll -> IReleaseRetrofitDatasource.listAll -> com.google.gson.JsonSyntaxException: java.lang.NumberFormatException: For input string: \"1a\"")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_release_repeated() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherReleaseRepeated
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("FALHA DE ATUALIZAÇÃO DE DADOS! POR FAVOR, ENTRE EM CONTATO COM TI. InitialViewModel.onAccess -> InitialViewModel.updateAllDatabase -> UiStatusStateUpdateKt.executeUpdateSteps -> UiStatusStateUpdateKt.collectUpdateStep -> IUpdateTableRelease -> IReleaseRepository.addAll -> IReleaseRoomDatasource.addAll -> android.database.sqlite.SQLiteConstraintException: UNIQUE constraint failed: tb_release.id (code 1555 SQLITE_CONSTRAINT_PRIMARYKEY[1555])")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    @Test
    fun check_open_screen_and_msg_if_web_service_return_data_release_correct_and_finish_updated() =
        runTest(timeout = 1.minutes) {
            val mockWebServer = MockWebServer()
            mockWebServer.dispatcher = dispatcherRelease
            mockWebServer.start()
            BaseUrlModuleTest.url = mockWebServer.url("/").toString()
            inject()
            setContent()
            composeTestRule.onNodeWithTag(TAG_TOKEN_TEXT_FIELD_INITIAL_SCREEN).performTextInput("ABCDEF")
            composeTestRule.onNodeWithTag(TAG_PASSWORD_TEXT_FIELD_INITIAL_SCREEN).performTextInput("12345")
            composeTestRule.onNodeWithText("ACESSAR").performClick()
            composeTestRule.waitUntilTimeout()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertIsDisplayed()
            composeTestRule.onNodeWithTag("text_alert_dialog_simple").assertTextEquals("ATUALIZAÇÃO DE DADOS REALIZADO COM SUCESSO!")
            composeTestRule.waitUntilTimeout(10_000)
            mockWebServer.shutdown()
        }

    private fun setContent() {
        composeTestRule.setContent {
            InitialScreen()
        }
    }
}
