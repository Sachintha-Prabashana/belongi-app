package com.belongi.mobile.feature.item.di

import com.belongi.mobile.feature.item.data.remote.ItemApiService
import com.belongi.mobile.feature.item.data.repository.ItemRepositoryImpl
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ItemModule {

    @Binds
    @Singleton
    abstract fun bindItemRepository(
        impl: ItemRepositoryImpl
    ): ItemRepository

    companion object {
        @Provides
        @Singleton
        fun provideItemApiService(retrofit: Retrofit): ItemApiService =
            retrofit.create(ItemApiService::class.java)
    }
}
