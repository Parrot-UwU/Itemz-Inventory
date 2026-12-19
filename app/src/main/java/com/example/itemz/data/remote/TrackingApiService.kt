package com.example.itemz.data.remote

import com.example.itemz.data.remote.model.TrackingResponse
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface TrackingApiService {
    @GET("track")
    suspend fun trackPackage(
        @Header("X-API-Key") apiKey: String,
        @Query("courier") courier: String,
        @Query("tracking_number") trackingNumber: String
    ): Response<TrackingResponse>

    companion object {
        private const val BASE_URL = "https://api.trackcourier.io/v1/"

        fun create(): TrackingApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(TrackingApiService::class.java)
        }
    }
}
