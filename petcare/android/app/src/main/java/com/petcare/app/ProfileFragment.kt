package com.petcare.app

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope

class ProfileFragment : Fragment(R.layout.fragment_profile) {
    override fun onViewCreated(v: View, s: Bundle?) {
        fun fill() {
            v.findViewById<TextView>(R.id.tvAvatar).text = Net.session.nama.take(1).uppercase()
            v.findViewById<TextView>(R.id.tvNama).text = Net.session.nama
            v.findViewById<TextView>(R.id.tvKontak).text = "${Net.session.email}\n${Net.session.phone}"
        }
        fill()
        v.findViewById<View>(R.id.btnEdit).setOnClickListener {
            formDialog(requireContext(), "Edit Profil", listOf("Nama", "Nomor HP"), listOf(Net.session.nama, Net.session.phone)) { f ->
                apiCall(requireContext(), viewLifecycleOwner.lifecycleScope, { Net.api.updateProfile(mapOf("nama" to f[0], "phone" to f[1])) }) { u ->
                    u?.let { Net.session.save(Net.session.token, it); fill() }
                }
            }
        }
        v.findViewById<View>(R.id.btnLogout).setOnClickListener { requireActivity().logout() }
    }
}
