package com.example.projekt

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class ProduktyAdapter(
    private var produkty: MutableList<String>,
    private val dbHelper: DatabaseHelper,
    private val userId: Int,
    private val onDelete: () -> Unit // Callback, który będzie wywoływany po usunięciu produktu
) : RecyclerView.Adapter<ProduktyAdapter.ProduktyViewHolder>() {

    // Tworzymy widok dla każdego elementu
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProduktyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_produkt, parent, false)
        return ProduktyViewHolder(view)
    }

    // Ustawiamy dane dla elementu
    override fun onBindViewHolder(holder: ProduktyViewHolder, position: Int) {
        val produkt = produkty[position]
        holder.produktTextView.text = produkt

        // Kliknięcie na element listy, aby go usunąć
        holder.itemView.setOnClickListener {
            val produktName = produkty[position]
            val nazwaProdukt = produktName.split(" (")[0]  // Wydzielenie samej nazwy produktu

            dbHelper.usunProdukt(userId, nazwaProdukt)
            produkty.removeAt(position)
            notifyItemRemoved(position)

            Toast.makeText(it.context, "$nazwaProdukt został usunięty", Toast.LENGTH_SHORT).show()

            // Wywołanie callbacka, aby zaktualizować dane w Stronaglowna
            onDelete()
        }
    }

    // Zwracamy liczbę elementów w liście
    override fun getItemCount(): Int {
        return produkty.size
    }

    // Klasa ViewHolder
    inner class ProduktyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val produktTextView: TextView = itemView.findViewById(R.id.produktTextView)
    }

    // Metoda do aktualizacji danych
    fun updateData(newProdukty: List<String>) {
        produkty.clear()
        produkty.addAll(newProdukty)
        notifyDataSetChanged()
    }
}
