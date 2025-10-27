package com.example.livescore.data.remote.interceptors

import com.example.livescore.util.Constants
import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp Interceptor для автоматического добавления API-ключа в запросы к API-Baseball
 *
 * API-Baseball (как и все API-Sports) требует обязательного заголовка x-apisports-key
 * для аутентификации всех запросов.
 *
 * Этот интерпектор автоматически добавляет заголовок к каждому запросу,
 * избавляя от необходимости указывать его вручную в каждом методе.
 *
 * Использование:
 * ```
 * val client = OkHttpClient.Builder()
 *     .addInterceptor(ApiBaseballInterceptor())
 *     .build()
 * ```
 *
 * Пример добавленного заголовка:
 * ```
 * x-apisports-key: 10be7a1b020acae1b354c5b3a895b8a2
 * ```
 */
class ApiBaseballInterceptor : Interceptor {

    /**
     * Перехватывает запрос и добавляет заголовок API-ключа
     *
     * @param chain Цепочка interceptor'ов OkHttp
     * @return Response с добавленным заголовком
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Добавляем заголовок x-apisports-key к запросу
        val requestWithApiKey = originalRequest.newBuilder()
            .addHeader(Constants.API_BASEBALL_HEADER_KEY, Constants.API_BASEBALL_KEY)
            .build()

        // Продолжаем цепочку с модифицированным запросом
        return chain.proceed(requestWithApiKey)
    }
}
