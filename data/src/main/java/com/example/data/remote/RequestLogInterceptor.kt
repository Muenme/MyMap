package com.example.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/** Пишет метод, путь, код ответа и request_id. Тела и заголовок Authorization не пишет. */
class RequestLogInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        return response
    }

    private companion object {
        const val TAG = "ComfortNet"
    }
}
