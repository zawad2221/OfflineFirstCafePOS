package com.example.offlinefirstcafepos.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.LocalTime
import javax.inject.Singleton
import java.time.Instant

@Module
@InstallIn(SingletonComponent::class)
object GsonModule {
    @Provides
    @Singleton
    fun gson(): Gson = GsonBuilder()
        .registerTypeAdapter(
            Instant::class.java,
            JsonSerializer<Instant> { v, _, _ -> JsonPrimitive(v.toString()) })
        .registerTypeAdapter(
            Instant::class.java,
            JsonDeserializer { j, _, _ -> Instant.parse(j.asString) })
        .registerTypeAdapter(
            LocalTime::class.java,
            JsonSerializer<LocalTime> { v, _, _ -> JsonPrimitive(v.toString()) })
        .registerTypeAdapter(
            LocalTime::class.java,
            JsonDeserializer { j, _, _ -> LocalTime.parse(j.asString) })
        .create()
}