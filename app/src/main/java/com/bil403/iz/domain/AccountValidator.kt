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
    addAll(validateName(form.displayName))
    if (!UsernamePattern.matches(normalizeUsername(form.username))) add(FieldError.USERNAME_INVALID)
    addAll(validateNewPassword(form.password, form.passwordRepeat))
}

fun validateName(name: String): Set<FieldError> =
    if (name.trim().length in 1..MAX_NAME_LENGTH) emptySet() else setOf(FieldError.NAME_INVALID)

/** Kayıtta ve şifre değiştirmede aynı kural: iki yerde ayrı yazılıp zamanla ayrışmasın. */
fun validateNewPassword(password: String, repeat: String): Set<FieldError> = buildSet {
    if (password.length !in MIN_PASSWORD_LENGTH..MAX_PASSWORD_LENGTH) add(FieldError.PASSWORD_SHORT)
    if (password != repeat) add(FieldError.PASSWORD_MISMATCH)
}
