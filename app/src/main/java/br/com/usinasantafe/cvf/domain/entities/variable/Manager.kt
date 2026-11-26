package br.com.usinasantafe.cvf.domain.entities.variable

import br.com.usinasantafe.cvf.lib.StatusSend

data class Manager(
    val idRelease: Int? = null,
    val idFront: Int? = null,
    val qtdLimitCart: Int? = null,
    var statusSend: StatusSend = StatusSend.STARTED
)
