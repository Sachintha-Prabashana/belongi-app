package com.belongi.mobile.feature.claim.di

import com.belongi.mobile.feature.claim.data.remote.ClaimApiService
import com.belongi.mobile.feature.claim.data.repository.ClaimRepositoryImpl
import com.belongi.mobile.feature.claim.domain.repository.ClaimRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ClaimModule {

    @Binds
    @Singleton
    abstract fun bindClaimRepository(
        impl: ClaimRepositoryImpl
    ): ClaimRepository

    companion object {
        @Provides
        @Singleton
        fun provideClaimApiService(retrofit: Retrofit): ClaimApiService =
            retrofit.create(ClaimApiService::class.java)
    }
}
