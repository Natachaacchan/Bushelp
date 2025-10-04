package com.example.helpbus2.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.helpbus2.R
import com.example.helpbus2.model.Favorite

class FavoritesAdapter(
    private val items: MutableList<Favorite>,
    private val onCenter: (Favorite) -> Unit,
    private val onDelete: (Favorite) -> Unit
) : RecyclerView.Adapter<FavoritesAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvFavName)
        val tvCoords: TextView = view.findViewById(R.id.tvFavCoords)
        val btnCenter: ImageButton = view.findViewById(R.id.btnCenter)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_favorite, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val fav = items[position]
        holder.tvName.text = "${fav.name} (${fav.type})"
        holder.tvCoords.text = "${fav.lat}, ${fav.lon}"
        holder.btnCenter.setOnClickListener { onCenter(fav) }
        holder.btnDelete.setOnClickListener {
            onDelete(fav)
            // remove locally
            items.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateAll(newList: List<Favorite>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}
