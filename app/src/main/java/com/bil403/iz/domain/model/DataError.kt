package com.bil403.iz.domain.model

/** Veri katmanının anlatabildiği hatalar. Ekran, HTTP kodu ya da exception tipi bilmez. */
enum class DataError { NO_CONNECTION, UNAUTHORIZED, NOT_FOUND, SERVER, UNKNOWN }

/** Bir yenileme isteğinin sonucu. sealed: derleyici tüm ihtimalleri bilir. */
sealed interface RefreshResult {
    data object Success : RefreshResult
    data class Failure(val error: DataError) : RefreshResult
}

/** Veri döndüren isteklerin sonucu. Generic: her veri tipiyle kullanılabilir. */
sealed interface DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>
    data class Failure(val error: DataError) : DataResult<Nothing>
}
