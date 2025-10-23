package com.example.livescore.data.remote.interceptors

import com.example.livescore.util.Constants
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor для автоматического добавления API-ключа к запросам API-Basketball
 *
 * Добавляет заголовок x-apisports-key ко всем исходящим запросам
 * в соответствии с требованиями API-Basketball v1
 */
class ApiBasketballInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Добавляем заголовок с API-ключом
        val requestWithApiKey = originalRequest.newBuilder()
            .addHeader(Constants.API_BASKETBALL_HEADER_KEY, Constants.API_BASKETBALL_KEY)
            .build()

        return chain.proceed(requestWithApiKey)
    }
}