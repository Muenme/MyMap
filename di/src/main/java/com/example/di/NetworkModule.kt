package com.example.di

import android.content.Context
import com.example.data.BuildConfig
import com.example.data.auth.AuthInterceptor
import com.example.data.auth.SessionManager
import com.example.data.auth.TokenStorage
import com.example.data.location.FixedLocationProvider
import com.example.data.remote.ComfortMapApi
import com.example.data.remote.RequestLogInterceptor
import com.example.data.remote.SupabaseAuthApi
import com.example.data.repository.PointRepositoryImpl
import com.example.domain.repository.LocationProvider
import com.example.domain.repository.PointRepository
import com.example.domain.repository.SearchRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import com.example.data.remote.OverpassApi
import com.example.data.local.PointCache
import com.example.data.repository.SearchRepositoryImpl

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideTokenStorage(
        @ApplicationContext context: Context,
    ): TokenStorage = TokenStorage(context)

    @Provides
    @Singleton
    fun provideSessionManager(storage: TokenStorage): SessionManager {
        val authApi =
            Retrofit
                .Builder()
                .baseUrl("${BuildConfig.SUPABASE_URL}/")
                .client(OkHttpClient())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(SupabaseAuthApi::class.java)
        return SessionManager(authApi, storage, BuildConfig.SUPABASE_ANON_KEY)
    }

    @Provides
    @Singleton
    fun provideComfortMapApi(session: SessionManager): ComfortMapApi {
        val client =
            OkHttpClient
                .Builder()
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .addInterceptor(AuthInterceptor(session))
                .addInterceptor(RequestLogInterceptor())
                .build()
        return Retrofit
            .Builder()
            .baseUrl("${BuildConfig.SUPABASE_URL}/functions/v1/api/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ComfortMapApi::class.java)
    }

    @Provides
    @Singleton
    fun providePointRepository(
        api: ComfortMapApi,
        overpass: OverpassApi,
        cache: PointCache,
    ): PointRepository = PointRepositoryImpl(api, overpass, cache)

    @Provides
    @Singleton
    fun provideSearchRepository(api: ComfortMapApi): SearchRepository =
        SearchRepositoryImpl(api)

    @Provides
    @Singleton
    fun provideLocationProvider(): LocationProvider = FixedLocationProvider()

    @Provides
    @Singleton
    fun provideOverpassApi(): OverpassApi = Retrofit.Builder()
        .baseUrl("https://maps.vk.com/osm/tools/overpass/api/")
        .client(
            OkHttpClient.Builder()
                .addInterceptor { chain ->
                    chain.proceed(
                        chain.request().newBuilder()
                            .header("User-Agent", "ComfortMap/0.1 (student project)")
                            .build(),
                    )
                }
                .addInterceptor { chain ->
                    val response = chain.proceed(chain.request())
                    if (!response.isSuccessful) {
                        android.util.Log.d(
                            "OsmDebug",
                            "osm http=${response.code} body=${response.peekBody(300).string()}",
                        )
                    }
                    response
                }
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS_OSM, TimeUnit.SECONDS)
                .build(),
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OverpassApi::class.java)
    private const val TIMEOUT_SECONDS = 100L
    private const val TIMEOUT_SECONDS_OSM = 1000L
}
