// app/src/main/java/com/example/visiteurapp/network/PrimVisiteur.kt
package com.example.visiteurapp.network

data class PrimVisiteur(
    val id: Long? = null,
    val nom: String = "",
    val nombreJours: Int = 0,
    val tarifJournalier: Double = 0.0,
    val tarif: Double = 0.0
) {
   // val tarif: Double get() = nombreJours * tarifJournalier
}

data class PrimStats(
    val total: Double,
    val min: Double,
    val max: Double
)