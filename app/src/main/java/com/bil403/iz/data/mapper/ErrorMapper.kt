package com.bil403.iz.data.mapper

import com.bil403.iz.domain.model.DataError
import retrofit2.HttpException
import java.io.IOException

/** Teknik hatayı uygulamanın diline çevirir (Hafta 5: HTTP durum kodları). */
fun Throwable.toDataError(): DataError = when (this) {
    is IOException -> DataError.NO_CONNECTION          // İnternet yok, zaman aşımı, DNS
    is HttpException -> when (code()) {
        401, 403 -> DataError.UNAUTHORIZED             // 4xx: hata bizde (token)
        404 -> DataError.NOT_FOUND
        in 500..599 -> DataError.SERVER                // 5xx: hata sunucuda
        else -> DataError.UNKNOWN
    }
    else -> DataError.UNKNOWN
}
