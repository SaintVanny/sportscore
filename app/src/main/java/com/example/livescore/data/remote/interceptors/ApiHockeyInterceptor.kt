package com.example.livescore.data.remote.interceptors

import com.example.livescore.util.Constants
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor для автоматического добавления заголовка API-ключа
 * к каждому запросу к API-Hockey v1
 *
 * Добавляет заголовок: x-apisports-key: YOUR_API_KEY
 *
 * Используется в OkHttpClient для ApiHockeyApi:
 * ```
 * OkHttpClient.Builder()
 *     .addInterceptor(ApiHockeyInterceptor())
 *     .build()
 * ```
 */
class ApiHockeyInterceptor : Interceptor {

    /**
     * Перехватывает каждый запрос и добавляет x-apisports-key заголовок
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Создаём новый запрос с добавленным заголовком API-ключа
        val requestWithApiKey = originalRequest.newBuilder()
            .addHeader(Constants.API_HOCKEY_HEADER_KEY, Constants.API_HOCKEY_KEY)
            .build()

        return chain.proceed(requestWithApiKey)
    }
}
