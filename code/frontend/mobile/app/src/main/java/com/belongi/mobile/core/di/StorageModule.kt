package com.belongi.mobile.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.belongi.mobile.core.session.EncryptedSessionSerializer
import com.belongi.mobile.core.session.KeystoreCryptoManager
import com.belongi.mobile.core.session.StoredSessionPayload
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {

    @Provides
    @Singleton
    fun provideEncryptedSessionDataStore(
        @ApplicationContext context: Context,
        cryptoManager: KeystoreCryptoManager,
        json: Json
    ): DataStore<StoredSessionPayload> = DataStoreFactory.create(
        serializer = EncryptedSessionSerializer(cryptoManager, json),
        corruptionHandler = ReplaceFileCorruptionHandler { StoredSessionPayload() },
        produceFile = { File(context.filesDir, "datastore/auth_session.pb") }
    )

    @Provides
    @Singleton
    @Named("user_preferences")
    fun provideUserPreferencesDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        produceFile = { context.preferencesDataStoreFile("user_preferences") }
    )
}
