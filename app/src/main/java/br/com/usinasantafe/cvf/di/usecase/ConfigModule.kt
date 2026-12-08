package br.com.usinasantafe.cvf.di.usecase

import br.com.usinasantafe.cvf.domain.usecases.config.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface ConfigModule {

    @Binds
    @Singleton
    fun bindUpdateConfig(usecase: IUpdateConfig): UpdateConfig

    @Binds
    @Singleton
    fun bindSetFinishUpdateAllTable(usecase: ISetFinishUpdateAllTable): SetFinishUpdateAllTable

    @Binds
    @Singleton
    fun bindGetConfig(usecase: IGetConfig): GetConfig

    @Binds
    @Singleton
    fun bindSetStatusSend(usecase: ISetStatusSend): SetStatusSend

    @Binds
    @Singleton
    fun bindCheckPassword(usecase: ICheckPassword): CheckPassword

    @Binds
    @Singleton
    fun bindSetTokenFCM(usecase: ISetTokenFCM): SetTokenFCM

    @Binds
    @Singleton
    fun bindGetStatusSend(usecase: IGetStatusSend): GetStatusSend

    @Binds
    @Singleton
    fun bindSendResponse(usecase: ISendResponse): SendResponse

    @Binds
    @Singleton
    fun bindGetTypeInput(usecase: IGetTypeInput): GetTypeInput

}