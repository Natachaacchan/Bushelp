package com.example.helpbus2.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.helpbus2.R
import com.example.helpbus2.adapters.HomeAdapter
import com.example.helpbus2.model.Terminal

class HomeFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: HomeAdapter
    private lateinit var etSearch: EditText
    private val terminalList = mutableListOf<Terminal>()
    private val filteredList = mutableListOf<Terminal>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val v = inflater.inflate(R.layout.fragment_home, container, false)

        recyclerView = v.findViewById(R.id.recyclerHome)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        etSearch = v.findViewById(R.id.etSearch)

        // Dados simulados de SC
        terminalList.add(
            Terminal("Terminal Centro (Florianópolis)", listOf("100", "330", "431"))
        )
        terminalList.add(
            Terminal("Rodoviária Rita Maria (Florianópolis)", listOf("110", "131", "210"))
        )
        terminalList.add(
            Terminal("Terminal Itajaí", listOf("001", "010", "020"))
        )
        terminalList.add(
            Terminal("Balneário Camboriú - Centro", listOf("001", "002", "006"))
        )
        terminalList.add(
            Terminal("Joinville - Terminal Central", listOf("101", "105", "120"))
        )

        filteredList.addAll(terminalList)

        adapter = HomeAdapter(requireContext(), filteredList)
        recyclerView.adapter = adapter

        // Filtro de pesquisa
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().lowercase()
                filteredList.clear()
                filteredList.addAll(
                    terminalList.filter {
                        it.name.lowercase().contains(query) ||
                                it.lines.any { line -> line.contains(query) }
                    }
                )
                adapter.notifyDataSetChanged()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        return v
    }
}
