package com.example.helpbus2.fragments

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.helpbus2.R

class LinesFragment : Fragment() {
    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val v = inflater.inflate(R.layout.fragment_lines, container, false)

        val txtLine = v.findViewById<TextView>(R.id.txtLine)
        txtLine.text = "Detalhes da Linha 111 - UFSC / Centro"

        return v
    }
}
