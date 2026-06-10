// app/src/main/java/com/example/visiteurapp/network/PrimApiService.kt
package com.example.visiteurapp.network

import retrofit2.http.*

// DTO pour création (sans id)
data class PrimVisiteurRequest(
    val nom: String,
    val nombreJours: Int,
    val tarifJournalier: Double
)

interface PrimApiService {

    @GET("prim/visiteurs")
    suspend fun getAll(): List<PrimVisiteur>

    // ✅ POST avec DTO sans id
    @POST("prim/visiteurs")
    suspend fun create(@Body v: PrimVisiteurRequest): PrimVisiteur

    // ✅ PUT avec DTO sans id (l'id est dans l'URL)
    @PUT("prim/visiteurs/{id}")
    suspend fun update(@Path("id") id: Long, @Body v: PrimVisiteurRequest): PrimVisiteur

    @DELETE("prim/visiteurs/{id}")
    suspend fun delete(@Path("id") id: Long)

    @GET("prim/visiteurs/stats")
    suspend fun getStats(): Map<String, Double>
}