package br.com.usinasantafe.cvf.infra.repositories.stable

import br.com.usinasantafe.cvf.domain.entities.stable.Equip
import br.com.usinasantafe.cvf.domain.repositories.stable.EquipRepository
import br.com.usinasantafe.cvf.infra.datasource.retrofit.stable.EquipRetrofitDatasource
import br.com.usinasantafe.cvf.infra.datasource.room.stable.EquipRoomDatasource
import br.com.usinasantafe.cvf.infra.models.retrofit.stable.retrofitModelToEntity
import br.com.usinasantafe.cvf.infra.models.retrofit.stable.retrofitModelToRoomModel
import br.com.usinasantafe.cvf.infra.models.room.stable.entityToRoomModel
import br.com.usinasantafe.cvf.infra.models.room.stable.roomModelToEntity
import br.com.usinasantafe.cvf.lib.TypeEquip
import br.com.usinasantafe.cvf.utils.EmptyResult
import br.com.usinasantafe.cvf.utils.call
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import javax.inject.Inject

class IEquipRepository @Inject constructor(
    private val equipRetrofitDatasource: EquipRetrofitDatasource,
    private val equipRoomDatasource: EquipRoomDatasource
): EquipRepository {

    override suspend fun addAll(list: List<Equip>): EmptyResult =
        call(getClassAndMethod()) {
            val roomModelList = list.map { it.entityToRoomModel() }
            equipRoomDatasource.addAll(roomModelList).getOrThrow()
        }

    override suspend fun deleteAll(): EmptyResult =
        call(getClassAndMethod()) {
            equipRoomDatasource.deleteAll().getOrThrow()
        }

    override suspend fun listAll(token: String): Result<List<Equip>> =
        call(getClassAndMethod()) {
            val modelList = equipRetrofitDatasource.listAll(token).getOrThrow()
            modelList.map { it.retrofitModelToEntity() }
        }

    override suspend fun checkByNroCart(token: String, nro: Int): Result<Equip> =
        call(getClassAndMethod()) {
            val modelRetrofit = equipRetrofitDatasource.checkByNroCart(token, nro).getOrThrow()
            if(modelRetrofit.nro == 0) {
                equipRoomDatasource.deleteByNro(nro).getOrThrow()
                return@call modelRetrofit.retrofitModelToEntity()
            }
            equipRoomDatasource.add(modelRetrofit.retrofitModelToRoomModel()).getOrThrow()
            modelRetrofit.retrofitModelToEntity()
        }

    override suspend fun checkByNroTruckAndIdFront(token: String, nro: Int, idFront: Int): Result<Equip> =
        call(getClassAndMethod()) {
            val modelRetrofit = equipRetrofitDatasource.checkByNroTruckAndIdFront(token, nro, idFront).getOrThrow()
            if(modelRetrofit.nro == 0) {
                equipRoomDatasource.deleteByNro(nro).getOrThrow()
                return@call modelRetrofit.retrofitModelToEntity()
            }
            equipRoomDatasource.add(modelRetrofit.retrofitModelToRoomModel()).getOrThrow()
            modelRetrofit.retrofitModelToEntity()
        }

    override suspend fun checkByNroCart(nro: Int): Result<Boolean> =
        call(getClassAndMethod()) {
            if(!equipRoomDatasource.hasByNro(nro).getOrThrow()) return@call false
            val type = equipRoomDatasource.getTypeByNro(nro).getOrThrow()
            type == TypeEquip.CART
        }

    override suspend fun checkByNroTruck(nro: Int): Result<Boolean> =
        call(getClassAndMethod()) {
            if(!equipRoomDatasource.hasByNro(nro).getOrThrow()) return@call false
            val type = equipRoomDatasource.getTypeByNro(nro).getOrThrow()
            type == TypeEquip.TRUCK
        }

    override suspend fun getById(id: Int): Result<Equip> =
        call(getClassAndMethod()) {
            equipRoomDatasource.getById(id).getOrThrow().roomModelToEntity()
        }

    override suspend fun getIdByNro(nro: Int): Result<Int> =
        call(getClassAndMethod()) {
            equipRoomDatasource.getIdByNro(nro).getOrThrow()
        }

    override suspend fun getCdClassOperByNro(nro: Int): Result<Int> =
        call(getClassAndMethod()) {
            equipRoomDatasource.getCdClassOperByNro(nro).getOrThrow()
        }

    override suspend fun hasByTag(tag: String): Result<Boolean> =
        call(getClassAndMethod()) {
            equipRoomDatasource.hasByTag(tag).getOrThrow()
        }

    override suspend fun getNroByTag(tag: String): Result<Int?> =
        call(getClassAndMethod()) {
            equipRoomDatasource.getNroByTag(tag).getOrThrow()
        }

}