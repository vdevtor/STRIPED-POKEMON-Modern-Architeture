package com.vitorthemyth.network.di

import com.squareup.moshi.Moshi
import com.vitorthemyth.network.BuildConfig
import com.vitorthemyth.network.config.NetworkConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit

fun networkModule(
    config: NetworkConfig
) = module {

    single<NetworkConfig> {
        config
    }

    single<Moshi> {
        provideMoshi()
    }

    single<HttpLoggingInterceptor> {
        provideLoggingInterceptor(
            isDebug = BuildConfig.DEBUG
        )
    }

    single<Interceptor> {
        provideUserAgentInterceptor()
    }

    single<OkHttpClient> {
        provideOkhttpClient(
            userAgentInterceptor = get(),
            loggingInterceptor = get()
        )
    }

    single<Retrofit> {
        provideRetrofit(
            config = get(),
            moshi = get(),
            okHttpClient = get()
        )
    }
}

// we use single here cause creating each time moshi adapters ou
// retrofit instances for each repository could be expensive
// also we don't need that at all
// so for objects that represents an infrastructure i choose to use singleton
// for behaviors I use factory