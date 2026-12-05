package com.example.data.remote

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response

/** Пишет метод, путь, код ответа и request_id. Тела и заголовок Authorization не пишет. */
class RequestLogInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        Log.d(
            TAG,
            "${request.method} ${request.url.encodedPath} -> ${response.code} " +
                    "rid=${response.header("X-Request-Id")}",
        )
        return response
    }

    private companion object {
        const val TAG = "ComfortNet"
    }
}