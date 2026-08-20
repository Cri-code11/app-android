package com.tarragona.registroencendido

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // IMPORTANTE: esta es la URL de TU PC en la red local, no "localhost"
    // localhost desde el celular apuntaría al propio celular, no a tu PC
    private const val BASE_URL = "http://192.168.1.15:3000/"

    val api: RegistroApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RegistroApi::class.java)
    }
}