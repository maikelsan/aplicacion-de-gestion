package com.appgestion.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
data class DolarResponse(
    val serie: List<ValorDolar>
)

data class ValorDolar(
    val fecha: String,
    val valor: Double
)

interface ExternalApiService {
    @GET("api/dolar")
    suspend fun obtenerDolar(): DolarResponse
}

object ExternalApiClient {
    private const val BASE_URL = "https://mindicador.cl/"

    val api: ExternalApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExternalApiService::class.java)
    }
}