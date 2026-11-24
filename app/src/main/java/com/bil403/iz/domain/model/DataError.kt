package com.bil403.iz.domain.model

/** Veri katmanının anlatabildiği hatalar. Ekran, HTTP kodu ya da exception tipi bilmez. */
enum class DataError { NO_CONNECTION, UNAUTHORIZED, NOT_FOUND, SERVER, UNKNOWN }

/** Bir yenileme isteğinin sonucu. sealed: derleyici tüm ihtimalleri bilir. */
sealed interface RefreshResult {
    data object Success : RefreshResult
    data class Failure(val error: DataError) : RefreshResult
}
