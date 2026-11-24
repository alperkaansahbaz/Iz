package com.bil403.iz.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Şifre özeti (PBKDF2).
 *  - Tuz: her hesaba rastgele 16 bayt. Aynı şifreyi kullanan iki kişinin özeti farklı olur,
 *    hazır özet tabloları (rainbow table) işe yaramaz.
 *  - Yineleme: özet bilerek yavaş hesaplanır, deneme yanılma saldırısı pahalılaşır.
 * Yineleme sayısı özetle birlikte saklanır: ileride artırılırsa eski hesaplar da açılmaya devam eder.
 */
class PasswordHasher(private val iterations: Int = DEFAULT_ITERATIONS) {

    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        return listOf(iterations, encode(salt), encode(derive(password, salt, iterations))).joinToString(SEPARATOR)
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(SEPARATOR)
        val rounds = parts.getOrNull(0)?.toIntOrNull()
        if (parts.size != 3 || rounds == null) return false
        val expected = decode(parts[2])
        // isEqual: kaçıncı baytta ayrıldığına göre süresi değişmez (zamanlama saldırısına karşı).
        return MessageDigest.isEqual(expected, derive(password, decode(parts[1]), rounds))
    }

    private fun derive(password: String, salt: ByteArray, rounds: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, rounds, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun encode(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)
    private fun decode(text: String): ByteArray = Base64.getDecoder().decode(text)

    private companion object {
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
        const val DEFAULT_ITERATIONS = 120_000
        const val SALT_BYTES = 16
        const val KEY_BITS = 256
        const val SEPARATOR = ":"
    }
}
