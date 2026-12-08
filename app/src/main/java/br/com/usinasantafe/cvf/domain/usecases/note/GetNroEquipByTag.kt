package br.com.usinasantafe.cvf.domain.usecases.note

import br.com.usinasantafe.cvf.domain.repositories.stable.EquipRepository
import br.com.usinasantafe.cvf.utils.call
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import javax.inject.Inject

interface GetNroEquipByTag {
    suspend operator fun invoke(tag: String): Result<Int?>
}

class IGetNroEquipByTag @Inject constructor(
    private val equipRepository: EquipRepository
): GetNroEquipByTag {

    override suspend fun invoke(tag: String): Result<Int?> =
        call(getClassAndMethod()) {
            equipRepository.getNroByTag(tag).getOrThrow()
        }

}
