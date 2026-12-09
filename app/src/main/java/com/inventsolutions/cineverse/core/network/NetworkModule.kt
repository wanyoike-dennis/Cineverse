package com.inventsolutions.cineverse.core.network

import com.inventsolutions.cineverse.BuildConfig
import com.inventsolutions.cineverse.data.repository.TmdbMovieRepository
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val TMDB_BASE_URL = "https://api.themoviedb.org/3/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                val apiKey = BuildConfig.TMDB_API_KEY

                val authenticatedRequest = if (apiKey.isBlank()) {
                    originalRequest
                } else {
                    val authenticatedUrl = originalRequest.url.newBuilder()
                        .addQueryParameter("api_key", apiKey)
                        .build()
                    originalRequest.newBuilder()
                        .url(authenticatedUrl)
                        .build()
                }

                chain.proceed(authenticatedRequest)
            }

        if (BuildConfig.DEBUG) {
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
                redactQueryParams("api_key")
            }
            builder.addInterceptor(loggingInterceptor)
        }

        return builder.build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(TMDB_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideTmdbApiService(retrofit: Retrofit): TmdbApiService =
        retrofit.create(TmdbApiService::class.java)

    @Provides
    @Singleton
    fun provideMovieRepository(
        repository: TmdbMovieRepository
    ): MovieRepository = repository
}
