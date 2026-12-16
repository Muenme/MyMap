package com.example.data.remote

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

/** Собирает HttpException с телом ошибки так же, как его отдает Retrofit. */
fun httpException(
    code: Int,
    body: String? = null,
): HttpException {
    val errorBody = (body ?: "").toResponseBody("application/json".toMediaType())
    return HttpException(Response.error<Any>(code, errorBody))
}
