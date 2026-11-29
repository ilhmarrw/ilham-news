package com.ilhmarrw.news.di

import com.ilhmarrw.news.BuildConfig
import com.ilhmarrw.news.data.remote.NewsApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private const val BASE_URL = "https://newsapi.org/"
private const val API_KEY_HEADER = "X-Api-Key"

private val json = Json { ignoreUnknownKeys = true }

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
  @Provides
  @Singleton
  fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
    .addInterceptor { chain ->
      chain.proceed(chain.request().newBuilder().header(API_KEY_HEADER, BuildConfig.NEWS_API_KEY).build())
    }
    .apply {
      if (BuildConfig.DEBUG) {
        addInterceptor(
          HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
            redactHeader(API_KEY_HEADER)
          }
        )
      }
    }
    .build()

  @Provides
  @Singleton
  fun provideRetrofit(client: OkHttpClient): Retrofit = createRetrofit(BASE_URL, client)

  @Provides
  @Singleton
  fun provideNewsApi(retrofit: Retrofit): NewsApi = retrofit.create(NewsApi::class.java)
}

internal fun createRetrofit(baseUrl: String, client: OkHttpClient): Retrofit = Retrofit.Builder()
  .baseUrl(baseUrl)
  .client(client)
  .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
  .build()
