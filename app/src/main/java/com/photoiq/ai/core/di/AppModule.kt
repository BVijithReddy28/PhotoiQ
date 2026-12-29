package com.photoiq.ai.core.di

import android.content.Context
import androidx.room.Room
import com.photoiq.ai.BuildConfig
import com.photoiq.ai.camera.LevelSensor
import com.photoiq.ai.data.local.db.AiGuidanceDao
import com.photoiq.ai.data.local.db.PhotoAnalysisDao
import com.photoiq.ai.data.local.db.PhotoIQDatabase
import com.photoiq.ai.data.remote.PhotoIQApi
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
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(28, TimeUnit.SECONDS)
            .writeTimeout(24, TimeUnit.SECONDS)
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                }
            )
        }
        return builder.build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.DEFAULT_BACKEND_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun providePhotoIQApi(retrofit: Retrofit): PhotoIQApi = retrofit.create(PhotoIQApi::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PhotoIQDatabase {
        return Room.databaseBuilder(
            context,
            PhotoIQDatabase::class.java,
            "photoiq_ai.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun providePhotoAnalysisDao(db: PhotoIQDatabase): PhotoAnalysisDao = db.photoAnalysisDao()

    @Provides
    fun provideAiGuidanceDao(db: PhotoIQDatabase): AiGuidanceDao = db.aiGuidanceDao()

    @Provides
    @Singleton
    fun provideLevelSensor(@ApplicationContext context: Context): LevelSensor = LevelSensor(context)
}
