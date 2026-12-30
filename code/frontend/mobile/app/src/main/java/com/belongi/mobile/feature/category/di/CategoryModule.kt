package com.belongi.mobile.feature.category.di

import com.belongi.mobile.feature.category.data.remote.CategoryApiService
import com.belongi.mobile.feature.category.data.repository.CategoryRepositoryImpl
import com.belongi.mobile.feature.category.domain.repository.CategoryRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CategoryModule {

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        impl: CategoryRepositoryImpl
    ): CategoryRepository

    companion object {
        @Provides
        @Singleton
        fun provideCategoryApiService(retrofit: Retrofit): CategoryApiService =
            retrofit.create(CategoryApiService::class.java)
    }
}
