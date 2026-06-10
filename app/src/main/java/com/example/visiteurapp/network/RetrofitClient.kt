// app/src/main/java/com/example/visiteurapp/network/RetrofitClient.kt
package com.example.visiteurapp.network

import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "http://10.110.126.95:8080/api/"

    private val gson = GsonBuilder()
        .setLenient()                // ✅ tolère les champs inconnus
        .serializeNulls()
        .create()

    val api: PrimApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(PrimApiService::class.java)
    }
}