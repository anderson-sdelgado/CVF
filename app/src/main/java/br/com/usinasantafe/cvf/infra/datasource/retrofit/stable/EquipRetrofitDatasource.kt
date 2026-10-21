package br.com.usinasantafe.cvf.infra.datasource.retrofit.stable

import br.com.usinasantafe.cvf.infra.models.retrofit.stable.EquipRetrofitModel

interface EquipRetrofitDatasource {
    suspend fun listAll(token: String): Result<List<EquipRetrofitModel>>
    suspend fun checkByNroCart(token: String, nro: Int): Result<EquipRetrofitModel>
    suspend fun checkByNroTruckAndIdFront(token: String, nro: Int, idFront: Int): Result<EquipRetrofitModel>
}