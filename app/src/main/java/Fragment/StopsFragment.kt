package com.example.helpbus2.fragments

import android.os.Bundle
import android.view.*
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.fragment.app.Fragment
import com.example.helpbus2.R

class StopsFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_stops, container, false)

        val stops = listOf("Terminal Centro", "Terminal Itajaí", "Terminal Joinville", "Balneário Camboriú")

        val listView = v.findViewById<ListView>(R.id.listStops)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, stops)
        listView.adapter = adapter

        return v
    }
}




