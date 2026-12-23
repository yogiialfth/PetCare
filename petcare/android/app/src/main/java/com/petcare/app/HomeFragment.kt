package com.petcare.app

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.children
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeFragment : Fragment(R.layout.fragment_home) {
    override fun onViewCreated(v: View, s: Bundle?) {
        v.findViewById<TextView>(R.id.tvHalo).text = "Halo, ${Net.session.nama.substringBefore(' ')}"
        v.findViewById<ViewGroup>(R.id.chips).children.forEach {
            it.setOnClickListener { (activity as MainActivity).open(R.id.nav_services) }
        }
        val ad = RowAdapter()
        v.findViewById<RecyclerView>(R.id.rv).apply {
            layoutManager = LinearLayoutManager(requireContext()); adapter = ad; isNestedScrollingEnabled = false
        }
        apiCall(requireContext(), viewLifecycleOwner.lifecycleScope, { Net.api.services() }) { l ->
            ad.rows = l.orEmpty().take(3).map { s ->
                Row(s.nama, s.kategori.cap(), "${s.harga.rupiah()}/${s.satuan}", onClick = { openDetail(requireContext(), s) })
            }
        }
    }
}
