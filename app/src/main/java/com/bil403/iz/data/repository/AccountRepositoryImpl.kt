package com.bil403.iz.data.repository

import com.bil403.iz.data.local.dao.UserDao
import com.bil403.iz.data.local.entity.SessionEntity
import com.bil403.iz.data.local.entity.UserEntity
import com.bil403.iz.data.security.PasswordHasher
import com.bil403.iz.di.DefaultDispatcher
import com.bil403.iz.domain.AccountForm
import com.bil403.iz.domain.model.AccountResult
import com.bil403.iz.domain.model.User
import com.bil403.iz.domain.normalizeUsername
import com.bil403.iz.domain.repository.AccountRepository
import com.bil403.iz.domain.repository.SessionProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

private const val GUEST_NAME = "Misafir"

/** @Singleton: oturum bilgisi tek yerde tutulur; hem hesap ekranları hem diğer depolar aynı örneği görür. */
@Singleton
class AccountRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val hasher: PasswordHasher,
    @DefaultDispatcher private val cpuDispatcher: CoroutineDispatcher,
) : AccountRepository, SessionProvider {

    override val currentUser: Flow<User?> =
        userDao.observeCurrentUser().map { it?.toDomain() }.distinctUntilChanged()

    override val userId: Flow<Long?> = userDao.observeUserId().distinctUntilChanged()

    override suspend fun guestHasData(): Boolean = userDao.guestHasData()

    override suspend fun register(form: AccountForm, claimGuest: Boolean): AccountResult {
        val user = UserEntity(
            username = normalizeUsername(form.username),
            displayName = form.displayName.trim(),
            passwordHash = onCpu { hasher.hash(form.password) },
            isGuest = false,
            createdAt = System.currentTimeMillis(),
        )
        return if (userDao.register(user, claimGuest)) AccountResult.SUCCESS else AccountResult.USERNAME_TAKEN
    }

    override suspend fun login(username: String, password: String): AccountResult {
        val user = userDao.findByUsername(normalizeUsername(username))
        val hash = user?.passwordHash
        // "Kullanıcı yok" ile "şifre yanlış" ayrılmaz: hangi adların kayıtlı olduğu dışarı sızmaz.
        if (hash == null || !onCpu { hasher.verify(password, hash) }) return AccountResult.INVALID_CREDENTIALS
        userDao.setSession(SessionEntity(userId = user.id))
        return AccountResult.SUCCESS
    }

    override suspend fun continueAsGuest() = userDao.continueAsGuest(
        UserEntity(
            username = null,
            displayName = GUEST_NAME,
            passwordHash = null,
            isGuest = true,
            createdAt = System.currentTimeMillis(),
        ),
    )

    override suspend fun logout() = userDao.clearSession()

    override suspend fun updateName(name: String) {
        val user = userDao.findCurrentUser() ?: return
        userDao.updateName(user.id, name.trim())
    }

    override suspend fun changePassword(current: String, new: String): AccountResult {
        val user = userDao.findCurrentUser() ?: return AccountResult.INVALID_CREDENTIALS
        if (!isPasswordCorrect(user, current)) return AccountResult.INVALID_CREDENTIALS
        userDao.updatePassword(user.id, onCpu { hasher.hash(new) })
        return AccountResult.SUCCESS
    }

    override suspend fun deleteAccount(password: String): AccountResult {
        val user = userDao.findCurrentUser() ?: return AccountResult.INVALID_CREDENTIALS
        // Açık bırakılmış telefonu eline alan biri hesabı silemesin diye şifre yeniden sorulur.
        if (!user.isGuest && !isPasswordCorrect(user, password)) return AccountResult.INVALID_CREDENTIALS
        userDao.delete(user.id)
        return AccountResult.SUCCESS
    }

    private suspend fun isPasswordCorrect(user: UserEntity, password: String): Boolean {
        val hash = user.passwordHash ?: return false
        return onCpu { hasher.verify(password, hash) }
    }

    /** Özet hesabı bilerek ağır: Default havuzunda yapılır, ekran donmaz (Hafta 3: Dispatchers). */
    private suspend fun <T> onCpu(block: () -> T): T = withContext(cpuDispatcher) { block() }
}

private fun UserEntity.toDomain() = User(id, username, displayName, isGuest)
