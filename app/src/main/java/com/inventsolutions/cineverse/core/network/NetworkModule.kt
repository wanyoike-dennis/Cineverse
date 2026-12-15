package com.inventsolutions.cineverse.core.network

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import com.inventsolutions.cineverse.BuildConfig
import com.inventsolutions.cineverse.data.repository.OfflineFirstMovieRepository
import com.inventsolutions.cineverse.data.repository.OfflineFirstTvShowRepository
import com.inventsolutions.cineverse.data.repository.TmdbMovieRepository
import com.inventsolutions.cineverse.data.repository.TmdbTvShowRepository
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import com.inventsolutions.cineverse.domain.repository.TvShowRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton
import javax.inject.Named

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val TMDB_BASE_URL = "https://api.themoviedb.org/3/"

    @Provides
    @Singleton
    fun provideNetworkMonitor(
        @ApplicationContext context: Context
    ): NetworkMonitor = ConnectivityNetworkMonitor(context)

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

        // Do not log request URLs: TMDB v3 authentication uses an api_key query parameter.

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
    @Named("remote")
    fun provideRemoteTvShowRepository(
        repository: TmdbTvShowRepository
    ): TvShowRepository = repository

    @Provides
    @Singleton
    fun provideTvShowRepository(
        repository: OfflineFirstTvShowRepository
    ): TvShowRepository = repository

    @Provides
    @Singleton
    @Named("remote")
    fun provideRemoteMovieRepository(
        repository: TmdbMovieRepository
    ): MovieRepository = repository

    @Provides
    @Singleton
    fun provideMovieRepository(
        repository: OfflineFirstMovieRepository
    ): MovieRepository = repository
}
