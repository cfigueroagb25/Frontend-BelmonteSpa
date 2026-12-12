package com.example.belmontespa.data.remote

import com.example.belmontespa.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class RetrofitClient {
    @Volatile var token: String? = null
    private val http = OkHttpClient.Builder().connectTimeout(8, TimeUnit.SECONDS).readTimeout(70, TimeUnit.SECONDS).writeTimeout(15, TimeUnit.SECONDS).callTimeout(75, TimeUnit.SECONDS).addInterceptor { chain ->
        val builder = chain.request().newBuilder()
        val path = chain.request().url().encodedPath()
        if (path != "/api/auth/login" && path != "/api/auth/register") token?.let { builder.header("Authorization", "Bearer $it") }
        chain.proceed(builder.build())
    }.build()
    private val retrofit = Retrofit.Builder().baseUrl(BuildConfig.BELMONTE_API_URL).client(http).addConverterFactory(GsonConverterFactory.create()).build()
    fun <T> crearApi(tipo: Class<T>): T = retrofit.create(tipo)
    fun checkout(path: String): String {
        require(path.matches(Regex("^/sandbox/checkout/[A-Za-z0-9-]+$")))
        return BuildConfig.BELMONTE_API_URL.trimEnd('/') + path
    }
}
