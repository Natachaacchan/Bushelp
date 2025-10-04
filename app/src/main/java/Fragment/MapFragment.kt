package com.example.helpbus2.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.helpbus2.R
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class MapFragment : Fragment() {

    private lateinit var map: MapView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val v = inflater.inflate(R.layout.fragment_map, container, false)

        // Configuração inicial do osmdroid
        Configuration.getInstance().userAgentValue = requireContext().packageName
        map = v.findViewById(R.id.map)
        map.setMultiTouchControls(true)

        // Centralizar em Santa Catarina (Florianópolis)
        val startPoint = GeoPoint(-27.5945, -48.5477)
        map.controller.setZoom(8.0)
        map.controller.setCenter(startPoint)

        // Lista de cidades/terminais (SC)
        val locais = listOf(
            Triple(-27.5945, -48.5477, "Florianópolis - Terminal Centro"),
            Triple(-26.3045, -48.8453, "Joinville - Terminal Central"),
            Triple(-26.9156, -48.8459, "Blumenau - Terminal Fonte"),
            Triple(-27.0000, -48.6353, "Balneário Camboriú - Rodoviária"),
            Triple(-26.9101, -48.6664, "Itajaí - Terminal Cidade")
        )

        // Adicionar marcadores
        for (local in locais) {
            val marker = Marker(map)
            marker.position = GeoPoint(local.first, local.second)
            marker.title = local.third
            map.overlays.add(marker)
        }

        return v
    }
}

