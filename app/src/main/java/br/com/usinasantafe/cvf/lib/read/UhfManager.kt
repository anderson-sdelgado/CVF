package br.com.usinasantafe.cvf.lib.read

import android.os.IBinder
import android.os.Parcel
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import br.com.usinasantafe.cvf.utils.handleFailure
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class UhfManager {

    companion object {

        private const val TAG = "UHF"

        private const val SERVICE_NAME =
            "uhfmanagerservice"

        /**
         * Descriptor real da biblioteca SEUIC.
         *
         * NÃO usar:
         * br.com.usinasantafe.tagintegration.uhfserver.IUHFManager
         */
        private const val DESCRIPTOR =
            "com.seuic.uhfserver.IUHFManager"

        private const val OPEN = 1
        private const val CLOSE = 2
        private const val IS_OPEN = 3

        private const val INVENTORY_START = 5
        private const val INVENTORY_STOP = 6

        private const val GET_TAGS = 8

        private const val GET_POWER = 12
        private const val SET_POWER = 13

        private const val GET_REGION = 14
        private const val SET_REGION = 15

        private const val POLL_DELAY = 50L
    }

    /**
     * Obtém o Binder do serviço UHF do AUTOID9U.
     */
    private fun getService(): IBinder? {

        return try {

            val serviceManager =
                Class.forName("android.os.ServiceManager")

            val method =
                serviceManager.getMethod(
                    "getService",
                    String::class.java
                )

            val binder =
                method.invoke(
                    null,
                    SERVICE_NAME
                ) as? IBinder

            binder
        } catch (e: Exception) {
            handleFailure(e, getClassAndMethod())
            null
        }
    }

    fun isAvailable(): Boolean {
        return getService() != null
    }

    /**
     * Abre o leitor UHF.
     */
    suspend fun open(): Boolean {
        return withContext(Dispatchers.IO) {
            booleanCommand(
                OPEN,
                "OPEN"
            )
        }
    }

    /**
     * Fecha o leitor UHF.
     *
     * Pela interface original da biblioteca:
     *
     * void close()
     *
     * Portanto NÃO devemos fazer readInt()
     * depois do transact.
     */
    suspend fun close(): Boolean {
        return withContext(Dispatchers.IO) {
            val binder =
                getService()
                    ?: return@withContext false

            val data =
                Parcel.obtain()

            val reply =
                Parcel.obtain()

            try {
                data.writeInterfaceToken(
                    DESCRIPTOR
                )
                binder.transact(
                    CLOSE,
                    data,
                    reply,
                    0
                )
                reply.readException()
                true
            } catch (e: Exception) {
                handleFailure(e, getClassAndMethod())
                false
            } finally {
                data.recycle()
                reply.recycle()
            }
        }
    }

    /**
     * Verifica se o leitor está aberto.
     */
    suspend fun isOpen(): Boolean {
        return withContext(Dispatchers.IO) {
            booleanCommand(
                IS_OPEN,
                "IS_OPEN"
            )
        }
    }

    /**
     * Inicia o inventário RFID.
     */
    suspend fun startInventory(): Boolean {
        return withContext(Dispatchers.IO) {
            booleanCommand(
                INVENTORY_START,
                "INVENTORY_START"
            )
        }
    }

    /**
     * Para o inventário RFID.
     */
    suspend fun stopInventory(): Boolean {
        return withContext(Dispatchers.IO) {
            booleanCommand(
                INVENTORY_STOP,
                "INVENTORY_STOP"
            )
        }
    }

    /**
     * Obtém as tags detectadas pelo leitor.
     */
    fun getTags(): List<AidlEPC> {

        val binder =
            getService()
                ?: return emptyList()

        val data =
            Parcel.obtain()

        val reply =
            Parcel.obtain()
        return try {
            data.writeInterfaceToken(
                DESCRIPTOR
            )
            binder.transact(
                GET_TAGS,
                data,
                reply,
                0
            )
            reply.readException()
            val tags =
                reply.createTypedArrayList(
                    AidlEPC.CREATOR
                ) ?: emptyList()
            tags
        } catch (e: Exception) {
            handleFailure(e, getClassAndMethod())
            emptyList()
        } finally {
            data.recycle()
            reply.recycle()
        }
    }

    /**
     * Faz uma leitura completa:
     *
     * 1. garante que o leitor está aberto
     * 2. inicia INVENTORY
     * 3. espera aparecer uma tag
     * 4. para imediatamente o INVENTORY
     * 5. retorna a primeira tag
     *
     * O método fica aguardando até encontrar uma tag.
     */
    /**
     * Faz uma leitura completa com timeout:
     *
     * 1. garante que o leitor está aberto
     * 2. inicia INVENTORY
     * 3. espera aparecer uma tag ou atingir o tempo limite
     * 4. para imediatamente o INVENTORY (no finally)
     * 5. retorna a tag ou null
     */
    suspend fun readSingleTag(timeoutMillis: Long = 5000): AidlEPC? {

        return withContext(Dispatchers.IO) {

            if (!isOpen()) {
                if (!open()) return@withContext null
            }

            stopInventory()
            delay(50)

            if (!startInventory()) {
                return@withContext null
            }

            var foundTag: AidlEPC? = null

            try {
                // O withTimeoutOrNull retornará a tag se encontrar, ou null se expirar
                foundTag = withTimeoutOrNull(timeoutMillis) {
                    var tag: AidlEPC? = null
                    while (tag == null) {
                        val tags = getTags()
                        tag = tags.firstOrNull { it.getEpc().isNotEmpty() }

                        if (tag == null) {
                            delay(POLL_DELAY)
                        }
                    }
                    tag // Retorna a tag encontrada para o withTimeoutOrNull
                }

            } catch (e: Exception) {
                handleFailure(e, getClassAndMethod())
            } finally {
                withContext(NonCancellable) {
                    stopInventory()
                }
            }

            foundTag
        }
    }

    /**
     * Executa comando que retorna boolean.
     */
    private fun booleanCommand(
        command: Int,
        name: String
    ): Boolean {

        val binder =
            getService()
                ?: return false

        val data =
            Parcel.obtain()

        val reply =
            Parcel.obtain()

        return try {

            data.writeInterfaceToken(
                DESCRIPTOR
            )

            binder.transact(
                command,
                data,
                reply,
                0
            )

            reply.readException()

            val result =
                reply.readInt() == 1

            result

        } catch (e: Exception) {
            handleFailure(e, getClassAndMethod())
            false

        } finally {

            data.recycle()
            reply.recycle()
        }
    }

    fun getPower(): Int? {

        val binder =
            getService()
                ?: return null

        val data =
            Parcel.obtain()

        val reply =
            Parcel.obtain()

        return try {

            data.writeInterfaceToken(
                DESCRIPTOR
            )

            binder.transact(
                GET_POWER,
                data,
                reply,
                0
            )

            reply.readException()

            reply.readInt()

        } catch (e: Exception) {
            handleFailure(e, getClassAndMethod())
            null

        } finally {

            data.recycle()
            reply.recycle()
        }
    }

    fun setPower(
        power: Int
    ): Boolean {

        val binder =
            getService()
                ?: return false

        val data =
            Parcel.obtain()

        val reply =
            Parcel.obtain()

        return try {

            data.writeInterfaceToken(
                DESCRIPTOR
            )

            data.writeInt(power)

            binder.transact(
                SET_POWER,
                data,
                reply,
                0
            )

            reply.readException()

            reply.readInt() == 1

        } catch (e: Exception) {
            handleFailure(e, getClassAndMethod())
            false

        } finally {

            data.recycle()
            reply.recycle()
        }
    }

    fun getRegion(): String? {

        val binder =
            getService()
                ?: return null

        val data =
            Parcel.obtain()

        val reply =
            Parcel.obtain()

        return try {

            data.writeInterfaceToken(
                DESCRIPTOR
            )

            binder.transact(
                GET_REGION,
                data,
                reply,
                0
            )

            reply.readException()

            reply.readString()

        } catch (e: Exception) {
            handleFailure(e, getClassAndMethod())
            null

        } finally {

            data.recycle()
            reply.recycle()
        }
    }

    fun setRegion(
        region: String
    ): Boolean {

        val binder =
            getService()
                ?: return false

        val data =
            Parcel.obtain()

        val reply =
            Parcel.obtain()

        return try {

            data.writeInterfaceToken(
                DESCRIPTOR
            )

            data.writeString(region)

            binder.transact(
                SET_REGION,
                data,
                reply,
                0
            )

            reply.readException()

            reply.readInt() == 1

        } catch (e: Exception) {
            handleFailure(e, getClassAndMethod())
            false

        } finally {

            data.recycle()
            reply.recycle()
        }
    }
}