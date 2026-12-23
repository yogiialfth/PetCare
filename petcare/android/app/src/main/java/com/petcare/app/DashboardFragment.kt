package com.petcare.app

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {
    override fun onViewCreated(v: View, s: Bundle?) {
        v.findViewById<View>(R.id.btnLogout).setOnClickListener { requireActivity().logout() }
        apiCall(requireContext(), viewLifecycleOwner.lifecycleScope, { Net.api.stats() }) { st ->
            st?.let {
                v.findViewById<TextView>(R.id.tvRes).text = "${it.reservasi}"
                v.findViewById<TextView>(R.id.tvCus).text = "${it.pelanggan}"
                v.findViewById<TextView>(R.id.tvSvc).text = "${it.layanan}"
                v.findViewById<TextView>(R.id.tvRev).text = it.pendapatan.rupiah()
            }
        }
    }
}
