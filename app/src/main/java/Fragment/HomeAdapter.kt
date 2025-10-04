package com.example.helpbus2.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.helpbus2.R
import com.example.helpbus2.model.Terminal

class HomeAdapter(private val context: Context, private val terminals: List<Terminal>) :
    RecyclerView.Adapter<HomeAdapter.TerminalViewHolder>() {

    class TerminalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTerminalName: TextView = itemView.findViewById(R.id.tvTerminalName)
        val lineContainer: LinearLayout = itemView.findViewById(R.id.lineContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TerminalViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_terminal, parent, false)
        return TerminalViewHolder(view)
    }

    override fun onBindViewHolder(holder: TerminalViewHolder, position: Int) {
        val terminal = terminals[position]
        holder.tvTerminalName.text = terminal.name

        // limpa antes de adicionar
        holder.lineContainer.removeAllViews()

        for (line in terminal.lines) {
            val tv = TextView(context)
            tv.text = line
            tv.setTextColor(ContextCompat.getColor(context, android.R.color.white))
            tv.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_blue_dark))
            tv.setPadding(20, 10, 20, 10)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(8, 0, 8, 0)
            tv.layoutParams = params

            holder.lineContainer.addView(tv)
        }
    }

    override fun getItemCount(): Int = terminals.size
}
