package com.bil403.iz.domain

import java.util.Locale

const val MIN_PASSWORD_LENGTH = 8
private const val MAX_PASSWORD_LENGTH = 64
private const val MAX_NAME_LENGTH = 30
private val UsernamePattern = Regex("[a-z0-9_.]{3,20}")

/** Formdaki metinler. toString şifreyi yazmaz: yanlışlıkla loga düşmesin. */
class AccountForm(
    val displayName: String = "",
    val username: String = "",
    val password: String = "",
    val passwordRepeat: String = "",
) {
    override fun toString() = "AccountForm(username=$username)"
}

enum class FieldError { NAME_INVALID, USERNAME_INVALID, PASSWORD_SHORT, PASSWORD_MISMATCH }

/**
 * "Ali" ile "ali" aynı kullanıcıdır. Locale.ROOT şart: Türkçe kuralda "I" harfi "ı" olur ve
 * aynı ad telefonun diline göre farklı yazılırdı.
 */
fun normalizeUsername(raw: String): String = raw.trim().lowercase(Locale.ROOT)

/** Kayıt kuralları: saf fonksiyon, bütün hatalar bir seferde döner (Hafta 3: Business Logic). */
fun validateRegistration(form: AccountForm): Set<FieldError> = buildSet {
    if (form.displayName.trim().length !in 1..MAX_NAME_LENGTH) add(FieldError.NAME_INVALID)
    if (!UsernamePattern.matches(normalizeUsername(form.username))) add(FieldError.USERNAME_INVALID)
    if (form.password.length !in MIN_PASSWORD_LENGTH..MAX_PASSWORD_LENGTH) add(FieldError.PASSWORD_SHORT)
    if (form.password != form.passwordRepeat) add(FieldError.PASSWORD_MISMATCH)
}
