package com.ppk.easytopup.feature.auth.data.repository

import com.ppk.easytopup.core.common.coroutines.artificialApiDelay
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.core.prefs.CachedUserBalance
import com.ppk.easytopup.core.prefs.UserPrefs
import com.ppk.easytopup.feature.auth.data.local.LocalUserDao
import com.ppk.easytopup.feature.auth.data.local.LocalUserEntity
import com.ppk.easytopup.feature.auth.data.local.PasswordHasher
import com.ppk.easytopup.feature.auth.domain.model.AuthError
import com.ppk.easytopup.feature.auth.domain.repository.AuthRepository
import java.util.UUID

/**
 * Local-only auth: credentials live in Room, session in DataStore.
 * Login identity is Myanmar mobile number (`09…`).
 */
internal class LocalAuthRepository(
    private val userDao: LocalUserDao,
    private val sessionStore: LocalSessionStore,
    private val prefs: UserPrefs,
    private val defaultBalanceMmk: Long = DEFAULT_BALANCE_MMK,
    private val clock: () -> Long = System::currentTimeMillis,
) : AuthRepository {

    override suspend fun signIn(phoneNumber: String, password: String): DataResult<Unit, AuthError> {
        artificialApiDelay()
        val user = userDao.findByPhone(phoneNumber)
            ?: return DataResult.Error(AuthError.INVALID_CREDENTIALS)
        if (user.passwordHash != PasswordHasher.hash(password)) {
            return DataResult.Error(AuthError.INVALID_CREDENTIALS)
        }
        sessionStore.setSession(
            userId = user.id,
            phoneNumber = user.phoneNumber,
            username = user.username,
        )
        return DataResult.Success(Unit)
    }

    override suspend fun signUp(
        phoneNumber: String,
        password: String,
        username: String,
    ): DataResult<Unit, AuthError> {
        artificialApiDelay()
        if (userDao.findByPhone(phoneNumber) != null) {
            return DataResult.Error(AuthError.PHONE_ALREADY_REGISTERED)
        }
        val user = LocalUserEntity(
            id = UUID.randomUUID().toString(),
            phoneNumber = phoneNumber,
            username = username,
            passwordHash = PasswordHasher.hash(password),
            createdAtMillis = clock(),
        )
        return try {
            userDao.insert(user)
            seedBalanceIfNeeded(user.id)
            sessionStore.setSession(
                userId = user.id,
                phoneNumber = user.phoneNumber,
                username = user.username,
            )
            DataResult.Success(Unit)
        } catch (_: Exception) {
            DataResult.Error(AuthError.PHONE_ALREADY_REGISTERED)
        }
    }

    private suspend fun seedBalanceIfNeeded(userId: String) {
        if (prefs.peekUserBalance(userId) != null) return
        prefs.saveUserBalance(
            userId,
            CachedUserBalance(balanceMmk = defaultBalanceMmk, syncedAtMillis = clock()),
        )
    }

    companion object {
        const val DEFAULT_BALANCE_MMK = 500_000L
    }
}
