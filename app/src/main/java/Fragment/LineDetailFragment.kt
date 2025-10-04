package com.example.helpbus2.fragments

import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.helpbus2.R

class LineDetailFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_line_detail, container, false)

        val txtLine = v.findViewById<TextView>(R.id.txtLine)
        val txtDelay = v.findViewById<TextView>(R.id.txtDelay)
        val txtRoute = v.findViewById<TextView>(R.id.txtRoute)

        txtLine.text = "Linha 111 - UFSC / Centro"
        txtDelay.text = "🚨 Atraso: 18 min"
        txtRoute.text = """
            ➤ UFSC
            ➤ Rua dos Ilhéus
            ➤ Av. Beira Mar
            ➤ Largo da Alfândega
            ➤ Terminal Integrado do Centro
        """.trimIndent()

        return v
    }
}
