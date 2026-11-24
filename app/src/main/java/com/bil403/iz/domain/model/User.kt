package com.bil403.iz.domain.model

import androidx.compose.runtime.Immutable

/** Oturumu açık kullanıcı. Şifre özeti veri katmanından dışarı hiç çıkmaz. */
@Immutable
data class User(
    val id: Long,
    val username: String?,
    val displayName: String,
    val isGuest: Boolean,
)

enum class AccountResult { SUCCESS, USERNAME_TAKEN, INVALID_CREDENTIALS }
