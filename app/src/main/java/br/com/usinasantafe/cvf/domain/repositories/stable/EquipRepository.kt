package br.com.usinasantafe.cvf.domain.repositories.stable

import br.com.usinasantafe.cvf.domain.entities.stable.Equip
import br.com.usinasantafe.cvf.utils.EmptyResult

interface EquipRepository {
    suspend fun addAll(list: List<Equip>): EmptyResult
    suspend fun deleteAll(): EmptyResult
    suspend fun listAll(token: String): Result<List<Equip>>
    suspend fun checkByNroCart(token: String, nro: Int): Result<Equip>
    suspend fun checkByNroTruckAndIdFront(token: String, nro: Int, idFront: Int): Result<Equip>
    suspend fun checkByNroCart(nro: Int): Result<Boolean>
    suspend fun checkByNroTruck(nro: Int): Result<Boolean>
    suspend fun getById(id: Int): Result<Equip>
    suspend fun getIdByNro(nro: Int): Result<Int>
    suspend fun getCdClassOperByNro(nro: Int): Result<Int>
    suspend fun hasByTag(tag: String): Result<Boolean>
    suspend fun getNroByTag(tag: String): Result<Int?>
}