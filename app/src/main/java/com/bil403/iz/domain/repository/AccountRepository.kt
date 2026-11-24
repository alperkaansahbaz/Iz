package com.bil403.iz.domain.repository

import com.bil403.iz.domain.AccountForm
import com.bil403.iz.domain.model.AccountResult
import com.bil403.iz.domain.model.User
import kotlinx.coroutines.flow.Flow

/** Açık oturumun kimliği. Kullanıcıya ait veri tutan depolar sadece bunu bilir. */
interface SessionProvider {
    /** null = oturum kapalı. */
    val userId: Flow<Long?>
}

/** Yerel hesaplar: bu cihazda durur, sunucuya gönderilmez. */
interface AccountRepository {
    val currentUser: Flow<User?>

    /** Hesaba aktarılabilecek misafir kaydı var mı? */
    suspend fun guestHasData(): Boolean
    suspend fun register(form: AccountForm, claimGuest: Boolean): AccountResult
    suspend fun login(username: String, password: String): AccountResult
    suspend fun continueAsGuest()
    suspend fun logout()

    suspend fun updateName(name: String)

    /** Mevcut şifre yanlışsa INVALID_CREDENTIALS. */
    suspend fun changePassword(current: String, new: String): AccountResult

    /** Hesabı ve ona ait her şeyi siler. Misafirde şifre sorulmaz. */
    suspend fun deleteAccount(password: String): AccountResult
}
