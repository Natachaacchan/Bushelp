package com.example.helpbus2.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.helpbus2.R

class ProfileFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val v = inflater.inflate(R.layout.fragment_profile, container, false)

        val txtUser = v.findViewById<TextView>(R.id.txtUser)
        txtUser.text = "Usuário: Acchan\nCidade: Florianópolis"

        return v
    }
}
