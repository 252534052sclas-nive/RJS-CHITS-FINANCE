package com.rjschits.finance.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 10.0.2.2 is the localhost address for the Android Emulator
    // If you are using a physical device, replace this with your machine's IP address (e.g., 192.168.1.5)
    private const val BASE_URL = "https://kjt14gk5-80.inc1.devtunnels.ms/"

    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(ApiService::class.java)
    }
}
