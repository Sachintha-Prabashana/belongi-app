package com.belongi.mobile.feature.admin.item.di

import com.belongi.mobile.feature.admin.item.data.remote.ItemAdminApiService
import com.belongi.mobile.feature.admin.item.data.repository.AdminItemRepositoryImpl
import com.belongi.mobile.feature.admin.item.domain.repository.AdminItemRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AdminItemModule {

    @Binds
    @Singleton
    abstract fun bindAdminItemRepository(
        impl: AdminItemRepositoryImpl
    ): AdminItemRepository

    companion object {
        @Provides
        @Singleton
        fun provideItemAdminApiService(retrofit: Retrofit): ItemAdminApiService =
            retrofit.create(ItemAdminApiService::class.java)
    }
}
