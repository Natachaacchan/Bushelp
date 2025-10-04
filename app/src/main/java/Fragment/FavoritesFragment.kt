package com.example.helpbus2.fragments

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.*
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.helpbus2.R
import com.example.helpbus2.adapters.FavoritesAdapter
import com.example.helpbus2.model.Favorite
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.OkHttpClient
import okhttp3.Request
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.lang.reflect.Type
import java.net.URLEncoder
import java.util.*
import kotlin.concurrent.thread

class FavoritesFragment : Fragment() {

    private lateinit var map: MapView
    private lateinit var recycler: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private val gson = Gson()
    private val prefsName = "favorites_prefs"
    private val keyFavorites = "favorites_json"
    private val client = OkHttpClient()
    private val markers = mutableMapOf<String, Marker>()
    private val favorites = mutableListOf<Favorite>()
    private lateinit var adapter: FavoritesAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_favorites, container, false)

        // osmdroid config
        Configuration.getInstance().userAgentValue = requireContext().packageName

        map = v.findViewById(R.id.mapFav)
        map.setMultiTouchControls(true)

        recycler = v.findViewById(R.id.recyclerFavorites)
        recycler.layoutManager = LinearLayoutManager(requireContext())

        fabAdd = v.findViewById(R.id.fabAddFavorite)
        fabAdd.setOnClickListener { showAddDialog() }

        adapter = FavoritesAdapter(favorites,
            onCenter = { fav -> centerOnFavorite(fav) },
            onDelete = { fav -> removeFavorite(fav) }
        )
        recycler.adapter = adapter

        loadFavorites()
        populateMarkers()

        return v
    }

    // Lifecycle do MapView
    override fun onResume() {
        super.onResume()
        map.onResume()
    }
    override fun onPause() {
        super.onPause()
        map.onPause()
    }
    override fun onDestroy() {
        super.onDestroy()
        map.onDetach()
    }

    // Carrega lista do SharedPreferences
    private fun loadFavorites() {
        val prefs = requireContext().getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val json = prefs.getString(keyFavorites, null)
        if (!json.isNullOrBlank()) {
            val type = object : TypeToken<List<Favorite>>() {}.type
            val list: List<Favorite> = gson.fromJson(json, type)
            favorites.clear()
            favorites.addAll(list)
            adapter.updateAll(favorites)
        }
    }

    private fun saveFavorites() {
        val prefs = requireContext().getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val json = gson.toJson(favorites)
        prefs.edit().putString(keyFavorites, json).apply()
    }

    private fun populateMarkers() {
        markers.clear()
        map.overlays.clear() // limpa antes de adicionar (se preferir, mantenha base)
        for (fav in favorites) {
            val marker = Marker(map)
            marker.position = GeoPoint(fav.lat, fav.lon)
            marker.title = "${fav.name} (${fav.type})"
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            map.overlays.add(marker)
            markers[fav.id] = marker
        }
    }

    private fun centerOnFavorite(fav: Favorite) {
        map.controller.setZoom(16.0)
        map.controller.setCenter(GeoPoint(fav.lat, fav.lon))
        markers[fav.id]?.showInfoWindow()
    }

    private fun removeFavorite(fav: Favorite) {
        // remove da lista e persiste
        favorites.removeAll { it.id == fav.id }
        saveFavorites()
        // remove marcador do mapa
        markers[fav.id]?.let { map.overlays.remove(it) }
        markers.remove(fav.id)
        adapter.updateAll(favorites)
    }

    // Dialog para adicionar favorito
    private fun showAddDialog() {
        val dlgView = layoutInflater.inflate(R.layout.dialog_add_favorite, null)
        val etName = dlgView.findViewById<EditText>(R.id.etFavName)
        val etAddr = dlgView.findViewById<EditText>(R.id.etAddressOrCoords)
        val spinner = dlgView.findViewById<Spinner>(R.id.spinnerType)

        val types = listOf("Casa", "Trabalho", "Outro")
        spinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, types)

        AlertDialog.Builder(requireContext())
            .setTitle("Adicionar Favorito")
            .setView(dlgView)
            .setPositiveButton("Adicionar") { _, _ ->
                val name = etName.text.toString().ifBlank { types[spinner.selectedItemPosition] }
                val type = types[spinner.selectedItemPosition]
                val addr = etAddr.text.toString().trim()

                // Se campo vazio, ignora
                if (addr.isBlank()) return@setPositiveButton

                // Verifica se é "lat,lon"
                val coords = parseCoords(addr)
                if (coords != null) {
                    addFavorite(name, type, coords.first, coords.second)
                } else {
                    // faz geocoding com Nominatim (background)
                    geocodeAddressAndAdd(addr, name, type)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun parseCoords(text: String): Pair<Double, Double>? {
        val parts = text.split(",").map { it.trim() }
        if (parts.size >= 2) {
            return try {
                val lat = parts[0].toDouble()
                val lon = parts[1].toDouble()
                Pair(lat, lon)
            } catch (e: Exception) {
                null
            }
        }
        return null
    }

    private fun addFavorite(name: String, type: String, lat: Double, lon: Double) {
        val id = UUID.randomUUID().toString()
        val fav = Favorite(id, name, type, lat, lon)
        favorites.add(fav)
        saveFavorites()
        adapter.updateAll(favorites)

        // adiciona marcador
        val marker = Marker(map)
        marker.position = GeoPoint(lat, lon)
        marker.title = "$name ($type)"
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        map.overlays.add(marker)
        markers[id] = marker

        // centraliza
        map.controller.setCenter(GeoPoint(lat, lon))
        map.controller.setZoom(16.0)
    }

    // Geocoding simples usando Nominatim (OpenStreetMap)
    private fun geocodeAddressAndAdd(address: String, name: String, type: String) {
        thread {
            try {
                val q = URLEncoder.encode(address, "UTF-8")
                val url = "https://nominatim.openstreetmap.org/search?q=$q&format=json&limit=1"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", requireContext().packageName) // importante para Nominatim
                    .build()

                val response = client.newCall(request).execute()
                val body = response.body?.string()
                if (!body.isNullOrBlank()) {
                    val type = object : TypeToken<Array<Map<String, Any>>>() {}.type
                    val arr: Array<Map<String, Any>> = gson.fromJson(body, type)
                    if (arr.isNotEmpty()) {
                        val first = arr[0]
                        val lat = (first["lat"] as String).toDouble()
                        val lon = (first["lon"] as String).toDouble()

                        requireActivity().runOnUiThread {
                            addFavorite(name, type, lat, lon)
                        }
                        return@thread
                    }
                }
                // se não encontrou
                requireActivity().runOnUiThread {
                    // feedback simples
                    android.widget.Toast.makeText(requireContext(), "Endereço não encontrado", android.widget.Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                requireActivity().runOnUiThread {
                    android.widget.Toast.makeText(requireContext(), "Erro no geocoding", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

private fun FavoritesFragment.addFavorite(
    name: String,
    type: java.lang.reflect.Type,
    lat: Double,
    lon: Double
) {
}

