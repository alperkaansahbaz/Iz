package com.bil403.iz.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Her API isteğine kimlik header'ını ekler (Hafta 5: HTTP isteği anatomisi, Headers).
 * Böylece uç noktaların hiçbiri token'dan haberdar olmaz.
 */
class AuthInterceptor(private val token: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/json")
            .build()
        return chain.proceed(request)
    }
}
