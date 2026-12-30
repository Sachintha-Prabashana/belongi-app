package com.belongi.mobile.feature.admin.category.di

import com.belongi.mobile.feature.admin.category.data.remote.CategoryAdminApiService
import com.belongi.mobile.feature.admin.category.data.repository.AdminCategoryRepositoryImpl
import com.belongi.mobile.feature.admin.category.domain.repository.AdminCategoryRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AdminCategoryModule {

    @Binds
    @Singleton
    abstract fun bindAdminCategoryRepository(
        impl: AdminCategoryRepositoryImpl
    ): AdminCategoryRepository

    companion object {
        @Provides
        @Singleton
        fun provideCategoryAdminApiService(retrofit: Retrofit): CategoryAdminApiService =
            retrofit.create(CategoryAdminApiService::class.java)
    }
}
