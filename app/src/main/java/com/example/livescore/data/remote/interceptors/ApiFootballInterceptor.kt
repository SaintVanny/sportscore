package com.example.livescore.data.remote.interceptors

import com.example.livescore.util.Constants
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor для автоматического добавления API-ключа к запросам API-Football
 *
 * Добавляет заголовок x-apisports-key ко всем исходящим запросам
 * в соответствии с требованиями API-Football v3
 */
class ApiFootballInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Добавляем заголовок с API-ключом
        val requestWithApiKey = originalRequest.newBuilder()
            .addHeader(Constants.API_FOOTBALL_HEADER_KEY, Constants.API_FOOTBALL_KEY)
            .build()

        return chain.proceed(requestWithApiKey)
    }
}
