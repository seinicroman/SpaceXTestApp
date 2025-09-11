package com.example.spacextestapp.network

import android.content.Context
import com.example.spacextestapp.network.http.ConnectivityInterceptor
import com.example.spacextestapp.network.http.HttpConfig
import com.example.spacextestapp.network.http.SpaceXApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        isLenient = true
    }

    @Provides @Singleton
    fun provideOkHttp(
        @ApplicationContext context: Context
    ): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .addInterceptor(ConnectivityInterceptor(context))
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header(HttpConfig.HEADER_ACCEPT, HttpConfig.MIME_JSON)
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(logging)
            .connectTimeout(HttpConfig.CONNECT_TIMEOUT.first, HttpConfig.CONNECT_TIMEOUT.second)
            .readTimeout(HttpConfig.READ_TIMEOUT.first, HttpConfig.READ_TIMEOUT.second)
            .writeTimeout(HttpConfig.WRITE_TIMEOUT.first, HttpConfig.WRITE_TIMEOUT.second)
            .build()
    }

    @Provides @Singleton
    fun provideRetrofit(json: Json, client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(HttpConfig.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides @Singleton
    fun provideSpaceXApi(retrofit: Retrofit): SpaceXApi =
        retrofit.create(SpaceXApi::class.java)
}