// app/src/main/java/com/example/visiteurapp/MainActivity.kt
package com.example.visiteurapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.visiteurapp.adapter.VisiteurAdapter
import com.example.visiteurapp.network.PrimVisiteur
import com.example.visiteurapp.network.PrimVisiteurRequest
import com.example.visiteurapp.network.RetrofitClient
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: VisiteurAdapter
    private var editingId: Long? = null

    private lateinit var etNom: EditText
    private lateinit var etNombreJours: EditText
    private lateinit var etTarifJournalier: EditText
    private lateinit var btnAjouter: Button
    private lateinit var btnModifier: Button
    private lateinit var btnAnnuler: Button
    private lateinit var tvStats: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etNom             = findViewById(R.id.etNom)
        etNombreJours     = findViewById(R.id.etNombreJours)
        etTarifJournalier = findViewById(R.id.etTarifJournalier)
        btnAjouter        = findViewById(R.id.btnAjouter)
        btnModifier       = findViewById(R.id.btnModifier)
        btnAnnuler        = findViewById(R.id.btnAnnuler)
        tvStats           = findViewById(R.id.tvStats)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = VisiteurAdapter(
            onEdit   = { v -> startEdit(v) },
            onDelete = { v -> confirmerSuppression(v) }
        )
        recyclerView.adapter = adapter

        btnAjouter.setOnClickListener  { ajouter() }
        btnModifier.setOnClickListener { modifier() }
        btnAnnuler.setOnClickListener  { annulerEdit() }

        findViewById<Button>(R.id.btnGraph).setOnClickListener {
            startActivity(Intent(this, GraphActivity::class.java))
        }

        loadAll()
    }

    override fun onResume() {
        super.onResume()
        loadAll()
    }

    private fun loadAll() {
        lifecycleScope.launch {
            try {
                val list = RetrofitClient.api.getAll()
                adapter.submitList(list)
                loadStats()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity,
                    "Erreur chargement: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadStats() {
        lifecycleScope.launch {
            try {
                val stats = RetrofitClient.api.getStats()
                val total = stats["total"]?.toLong() ?: 0L
                val min   = stats["min"]?.toLong()   ?: 0L
                val max   = stats["max"]?.toLong()   ?: 0L
                tvStats.text = "Total: $total Ar  |  Min: $min Ar  |  Max: $max Ar"
            } catch (e: Exception) {
                tvStats.text = "Stats indisponibles"
            }
        }
    }

    private fun getFormValues(): PrimVisiteurRequest? {
        val nom   = etNom.text.toString().trim()
        val jours = etNombreJours.text.toString().toIntOrNull()
        val tarif = etTarifJournalier.text.toString().toDoubleOrNull()

        if (nom.isEmpty()) {
            Toast.makeText(this, "Nom requis", Toast.LENGTH_SHORT).show()
            return null
        }
        if (jours == null || jours <= 0) {
            Toast.makeText(this, "Nombre de jours invalide", Toast.LENGTH_SHORT).show()
            return null
        }
        if (tarif == null || tarif <= 0) {
            Toast.makeText(this, "Tarif journalier invalide", Toast.LENGTH_SHORT).show()
            return null
        }
        return PrimVisiteurRequest(nom = nom, nombreJours = jours, tarifJournalier = tarif)
    }

    private fun ajouter() {
        val req = getFormValues() ?: return
        lifecycleScope.launch {
            try {
                // ✅ POST avec DTO sans id → Spring génère l'id automatiquement
                RetrofitClient.api.create(req)
                clearForm()
                loadAll()
                Toast.makeText(this@MainActivity, "Ajouté ✅", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity,
                    "Erreur ajout: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun modifier() {
        val id  = editingId ?: return
        val req = getFormValues() ?: return
        lifecycleScope.launch {
            try {
                // ✅ PUT avec id dans l'URL
                RetrofitClient.api.update(id, req)
                annulerEdit()
                loadAll()
                Toast.makeText(this@MainActivity, "Modifié ✅", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity,
                    "Erreur modification: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun startEdit(v: PrimVisiteur) {
        editingId = v.id
        etNom.setText(v.nom)
        etNombreJours.setText(v.nombreJours.toString())
        etTarifJournalier.setText(v.tarifJournalier.toString())
        btnAjouter.visibility  = Button.GONE
        btnModifier.visibility = Button.VISIBLE
        btnAnnuler.visibility  = Button.VISIBLE
    }

    private fun annulerEdit() {
        editingId = null
        clearForm()
        btnAjouter.visibility  = Button.VISIBLE
        btnModifier.visibility = Button.GONE
        btnAnnuler.visibility  = Button.GONE
    }

    private fun confirmerSuppression(v: PrimVisiteur) {
        AlertDialog.Builder(this)
            .setTitle("Supprimer")
            .setMessage("Supprimer \"${v.nom}\" ?")
            .setPositiveButton("Oui") { _, _ ->
                lifecycleScope.launch {
                    try {
                        RetrofitClient.api.delete(v.id!!)
                        loadAll()
                        Toast.makeText(this@MainActivity,
                            "Supprimé ✅", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this@MainActivity,
                            "Erreur suppression: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Non", null)
            .show()
    }

    private fun clearForm() {
        etNom.text.clear()
        etNombreJours.text.clear()
        etTarifJournalier.text.clear()
    }
}