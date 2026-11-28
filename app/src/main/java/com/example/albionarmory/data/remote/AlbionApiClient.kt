package com.example.albionarmory.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AlbionApiClient {
    private const val BASE_URL = "https://api.openalbion.com/api/v3/"

    val api: AlbionApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AlbionApi::class.java)
    }
}
