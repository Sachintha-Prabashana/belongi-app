package com.belongi.mobile.core.session

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import com.belongi.mobile.feature.auth.domain.model.AuthUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

class EncryptedSessionSerializer(
    private val cryptoManager: KeystoreCryptoManager,
    private val json: Json
) : Serializer<StoredSessionPayload> {

    override val defaultValue: StoredSessionPayload = StoredSessionPayload()

    override suspend fun readFrom(input: InputStream): StoredSessionPayload {
        val rawBytes = input.readBytes()
        if (rawBytes.isEmpty()) return defaultValue
        return try {
            val decrypted = cryptoManager.decrypt(rawBytes)
            json.decodeFromString(StoredSessionPayload.serializer(), decrypted.decodeToString())
        } catch (e: Exception) {
            throw CorruptionException("Unable to decrypt stored auth session", e)
        }
    }

    override suspend fun writeTo(t: StoredSessionPayload, output: OutputStream) {
        if (!t.isPresent) return
        val plaintext = json.encodeToString(StoredSessionPayload.serializer(), t).encodeToByteArray()
        output.write(cryptoManager.encrypt(plaintext))
        output.flush()
    }
}

@Singleton
class SessionManager @Inject constructor(
    private val sessionDataStore: DataStore<StoredSessionPayload>
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Loading)
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    @Volatile
    private var cachedPayload: StoredSessionPayload = StoredSessionPayload()

    init {
        scope.launch {
            sessionDataStore.data.collect { stored ->
                val now = Instant.now().epochSecond
                if (stored.isAccessTokenValid(now)) {
                    cachedPayload = stored
                    _sessionState.value = SessionState.Authenticated(stored.toAuthUser())
                } else {
                    cachedPayload = StoredSessionPayload()
                    _sessionState.value = SessionState.Unauthenticated
                    if (stored.isPresent) {
                        sessionDataStore.updateData { StoredSessionPayload() }
                    }
                }
            }
        }
    }

    fun currentAccessToken(): String? {
        val snapshot = cachedPayload
        val now = Instant.now().epochSecond
        return snapshot.accessToken.takeIf { snapshot.isAccessTokenValid(now) }
    }

    suspend fun saveSession(
        user: AuthUser,
        accessToken: String,
        refreshToken: String,
        tokenType: String,
        expiresInSeconds: Long
    ) {
        val expiresAt = Instant.now().epochSecond + expiresInSeconds.coerceAtLeast(0L)
        val payload = StoredSessionPayload(
            accessToken = accessToken,
            refreshToken = refreshToken,
            tokenType = tokenType,
            expiresAtEpochSeconds = expiresAt,
            userId = user.id,
            fullName = user.fullName,
            email = user.email,
            profileImageUrl = user.profileImageUrl,
            role = user.role,
            accountStatus = user.accountStatus,
            emailVerified = user.emailVerified
        )
        cachedPayload = payload
        _sessionState.value = SessionState.Authenticated(user)
        sessionDataStore.updateData { payload }
    }

    suspend fun clearSession() {
        cachedPayload = StoredSessionPayload()
        _sessionState.value = SessionState.Unauthenticated
        sessionDataStore.updateData { StoredSessionPayload() }
    }
}
