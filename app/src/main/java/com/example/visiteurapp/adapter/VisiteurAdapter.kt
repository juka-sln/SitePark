// app/src/main/java/com/example/visiteurapp/adapter/VisiteurAdapter.kt
package com.example.visiteurapp.adapter

import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.visiteurapp.R
import com.example.visiteurapp.network.PrimVisiteur

class VisiteurAdapter(
    private val onEdit: (PrimVisiteur) -> Unit,
    private val onDelete: (PrimVisiteur) -> Unit
) : RecyclerView.Adapter<VisiteurAdapter.VH>() {

    private var items = listOf<PrimVisiteur>()

    fun submitList(list: List<PrimVisiteur>) {
        items = list
        notifyDataSetChanged()
    }

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvNom:    TextView = view.findViewById(R.id.tvNom)
        val tvJours:  TextView = view.findViewById(R.id.tvJours)
        val tvTarifJ: TextView = view.findViewById(R.id.tvTarifJ)
        val tvTarif:  TextView = view.findViewById(R.id.tvTarif)
        val btnEdit:  TextView = view.findViewById(R.id.btnEdit)
        val btnDelete:TextView = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_visiteur, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvNom.text    = item.nom
        holder.tvJours.text  = "Jours: ${item.nombreJours}"
        holder.tvTarifJ.text = "Tarif/J: ${item.tarifJournalier.toLong()} Ar"
        holder.tvTarif.text  = "Total: ${item.tarif.toLong()} Ar"  // ✅ depuis Spring

        holder.btnEdit.setOnClickListener   { onEdit(item) }
        holder.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount() = items.size
}