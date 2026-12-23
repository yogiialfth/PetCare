package com.petcare.app

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton

/** Satu fragment untuk semua daftar. Jenis daftar ditentukan argumen "type". */
class ListFragment : Fragment(R.layout.fragment_list) {
    companion object {
        fun new(type: String) = ListFragment().apply { arguments = bundleOf("type" to type) }
    }

    private val type by lazy { requireArguments().getString("type")!! }
    private val adapter = RowAdapter()

    override fun onViewCreated(v: View, s: Bundle?) {
        v.findViewById<TextView>(R.id.tvTitle).text = when (type) {
            "services" -> "Layanan"
            "reservations" -> "Reservasi Saya"
            "a_reservasi" -> "Kelola Reservasi"
            "a_layanan" -> "Kelola Layanan"
            "a_pelanggan" -> "Data Pelanggan"
            else -> "Jadwal Penitipan"
        }
        v.findViewById<RecyclerView>(R.id.rv).apply {
            layoutManager = LinearLayoutManager(requireContext()); adapter = this@ListFragment.adapter
        }
        v.findViewById<FloatingActionButton>(R.id.fab).apply {
            isVisible = type == "a_layanan"
            setOnClickListener { serviceForm(null) }
        }
    }

    override fun onResume() { super.onResume(); load() }

    private fun load() {
        val c = requireContext()
        val sc = viewLifecycleOwner.lifecycleScope
        when (type) {
            "services", "a_layanan" -> apiCall(c, sc, { Net.api.services() }) { l -> adapter.rows = l.orEmpty().map(::serviceRow) }
            "reservations" -> apiCall(c, sc, { Net.api.myReservations() }) { l -> adapter.rows = l.orEmpty().map { resRow(it, false) } }
            "a_reservasi" -> apiCall(c, sc, { Net.api.allReservations() }) { l -> adapter.rows = l.orEmpty().map { resRow(it, true) } }
            "a_jadwal" -> apiCall(c, sc, { Net.api.jadwal() }) { l -> adapter.rows = l.orEmpty().map { resRow(it, false) } }
            "a_pelanggan" -> apiCall(c, sc, { Net.api.customers() }) { l ->
                adapter.rows = l.orEmpty().map { Row(it.nama, "${it.email} • ${it.phone ?: "-"}", "${it.total_reservasi}x pesan") }
            }
        }
    }

    private fun serviceRow(s: Service): Row {
        val admin = type == "a_layanan"
        return Row(
            s.nama, s.kategori.cap(), "${s.harga.rupiah()}/${s.satuan}",
            action = if (admin) "Hapus" else null,
            onAction = {
                MaterialAlertDialogBuilder(requireContext()).setTitle("Hapus layanan?").setMessage(s.nama)
                    .setPositiveButton("Hapus") { _, _ ->
                        apiCall(requireContext(), viewLifecycleOwner.lifecycleScope, { Net.api.serviceDelete(mapOf("id" to "${s.id}")) }) { load() }
                    }.setNegativeButton("Batal", null).show()
            },
            onClick = { if (admin) serviceForm(s) else openDetail(requireContext(), s) }
        )
    }

    private fun serviceForm(s: Service?) {
        formDialog(
            requireContext(), if (s == null) "Tambah Layanan" else "Edit Layanan",
            listOf("Nama layanan", "Kategori (penitipan/perawatan)", "Harga (angka)", "Deskripsi", "Fasilitas (pisahkan koma)"),
            if (s == null) emptyList() else listOf(s.nama, s.kategori, "${s.harga}", s.deskripsi ?: "", s.fasilitas ?: "")
        ) { f ->
            val body = mapOf("id" to (s?.id?.toString() ?: ""), "nama" to f[0], "kategori" to f[1].lowercase(),
                "harga" to f[2], "deskripsi" to f[3], "fasilitas" to f[4])
            apiCall(requireContext(), viewLifecycleOwner.lifecycleScope, { Net.api.serviceSave(body) }) { load() }
        }
    }

    private fun resRow(r: Reservation, admin: Boolean): Row {
        val (label, bg, fg) = statusInfo(r.status)
        val next = when (r.status) {
            "menunggu" -> "Konfirmasi" to "diterima"
            "diterima" -> "Mulai" to "berlangsung"
            "berlangsung" -> "Selesai" to "selesai"
            else -> null
        }
        return Row(
            "${r.layanan} - ${r.nama_hewan}", "${r.tgl_mulai} s/d ${r.tgl_selesai}", r.total.rupiah(),
            pill = label, pillBg = bg, pillFg = fg,
            action = if (admin) next?.first else null,
            onAction = {
                apiCall(requireContext(), viewLifecycleOwner.lifecycleScope,
                    { Net.api.updateStatus(mapOf("id" to "${r.id}", "status" to next!!.second)) }) { load() }
            },
            onClick = {
                MaterialAlertDialogBuilder(requireContext()).setTitle("Detail Reservasi #${r.id}")
                    .setMessage(
                        "Layanan: ${r.layanan}\nPemilik: ${r.nama_pemilik}\nHewan: ${r.jenis_hewan} - ${r.nama_hewan}\n" +
                            "Tanggal: ${r.tgl_mulai} s/d ${r.tgl_selesai}\nCatatan: ${r.catatan?.ifBlank { "-" } ?: "-"}\n" +
                            "Total biaya: ${r.total.rupiah()}\nStatus: $label"
                    ).setPositiveButton("Tutup", null).show()
            }
        )
    }
}
