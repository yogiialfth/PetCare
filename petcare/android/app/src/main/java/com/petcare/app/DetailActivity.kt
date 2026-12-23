package com.petcare.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.chip.Chip
import com.petcare.app.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(b.root)
        @Suppress("DEPRECATION")
        val s = intent.getSerializableExtra("svc") as Service
        b.tvNama.text = s.nama
        b.tvDesk.text = s.deskripsi
        b.tvHarga.text = "${s.harga.rupiah()} / ${s.satuan}"
        s.fasilitas.orEmpty().split(",").filter { it.isNotBlank() }.forEach {
            b.chips.addView(Chip(this).apply { text = it.trim() })
        }
        b.btnBack.setOnClickListener { finish() }
        b.btnPesan.setOnClickListener {
            startActivity(Intent(this, BookingActivity::class.java).putExtra("service_id", s.id))
        }
    }
}
