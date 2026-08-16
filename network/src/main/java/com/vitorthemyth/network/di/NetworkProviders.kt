package com.vitorthemyth.network.di

import com.squareup.moshi.Moshi
import com.vitorthemyth.network.config.NetworkConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit


private const val USER_AGENT = "PokemonRevolut/1.0"


// now koin is only responsible for building the objects

// moshi is responsible converting kotlin/java into json objects it´s optimized for kotlin and
// android  it respect null safety and throws an exception warning about it
//with the ksp codegen runs at compile time meanwhile kotlinJsonFactory reflects at running  time
// It's a lot faster
internal fun provideMoshi(): Moshi {
    return Moshi.Builder()
        .build()
}


//retrofit is only an abstraction to transform kotlin functions into
//http quests, who´s in fact doing the request properly is the okhttpclient
//
internal fun provideRetrofit(
    config: NetworkConfig,
    moshi: Moshi,
    okHttpClient: OkHttpClient
): Retrofit {
    return Retrofit.Builder()
        .baseUrl(config.baseUrl)
        .client(okHttpClient)
        .addConverterFactory(
            MoshiConverterFactory.create(moshi)
        ).build()
}


//tracks everything being sent and received
//do not expose sensitive data on request
internal fun provideLoggingInterceptor(
    isDebug : Boolean
): HttpLoggingInterceptor {
    return HttpLoggingInterceptor().apply {
        level = if (isDebug) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }
}


internal fun provideUserAgentInterceptor(): Interceptor {
    return Interceptor { chain ->

        val request = chain.request()
            .newBuilder()
            .addHeader("User-Agent", USER_AGENT)
            .build()

        chain.proceed(request)
    }
}

internal fun provideOkhttpClient(
    userAgentInterceptor: Interceptor,
    loggingInterceptor: HttpLoggingInterceptor
): OkHttpClient {
    return OkHttpClient.Builder()
        .addInterceptor(userAgentInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
}


