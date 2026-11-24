package br.com.usinasantafe.cvf.domain.entities.variable

import br.com.usinasantafe.cvf.lib.StatusSend
import br.com.usinasantafe.cvf.lib.TypeInput
import java.util.Date

data class Config(
    var number: Long? = null,
    var password: String? = null,
    var version: String? = null,
    var idServ: Int? = null,
    var statusSend: StatusSend = StatusSend.STARTED,
    var flagUpdate: Boolean = false,
    var tokenFCM: String? = null,
    var dateHourPush: Date = Date(),
    var latitude: Double? = null,
    var longitude: Double? = null,
    var token: String? = null,
    var manager: Manager? = null,
    var typeInput: TypeInput? = null
)