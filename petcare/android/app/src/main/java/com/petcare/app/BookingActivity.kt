package com.petcare.app

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.petcare.app.databinding.ActivityBookingBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.max

class BookingActivity : AppCompatActivity() {
    private lateinit var b: ActivityBookingBinding
    private var list = listOf<Service>()
    private val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityBookingBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.etPemilik.setText(Net.session.nama)
        listOf(b.etMulai, b.etSelesai).forEach { et -> et.setOnClickListener { pick(et) } }

        apiCall(this, lifecycleScope, { Net.api.services() }) { l ->
            list = l.orEmpty()
            b.spLayanan.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, list.map { it.nama })
            val i = list.indexOfFirst { it.id == intent.getIntExtra("service_id", -1) }
            if (i >= 0) b.spLayanan.setSelection(i)
        }
        b.spLayanan.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) = estimate()
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        b.btnKonfirmasi.setOnClickListener { submit() }
    }

    private fun pick(et: EditText) {
        val c = Calendar.getInstance()
        DatePickerDialog(this, { _, y, m, d ->
            et.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)); estimate()
        }, c[Calendar.YEAR], c[Calendar.MONTH], c[Calendar.DAY_OF_MONTH]).show()
    }

    private fun time(t: String): Long? = try { fmt.parse(t)?.time } catch (e: Exception) { null }

    private fun estimate() {
        val s = list.getOrNull(b.spLayanan.selectedItemPosition) ?: return
        val a = time(b.etMulai.text.toString())
        val e = time(b.etSelesai.text.toString())
        if (a == null || e == null || e < a) { b.tvTotal.text = "-"; return }
        val days = max(1, ((e - a) / 86400000L).toInt())
        b.tvTotal.text = (if (s.satuan == "hari") s.harga * days else s.harga).rupiah()
    }

    private fun submit() {
        val s = list.getOrNull(b.spLayanan.selectedItemPosition) ?: return toast("Pilih layanan")
        val body = mapOf(
            "service_id" to "${s.id}",
            "nama_pemilik" to b.etPemilik.text.toString().trim(),
            "jenis_hewan" to if (b.rbAnjing.isChecked) "Anjing" else "Kucing",
            "nama_hewan" to b.etHewan.text.toString().trim(),
            "tgl_mulai" to b.etMulai.text.toString(),
            "tgl_selesai" to b.etSelesai.text.toString(),
            "catatan" to b.etCatatan.text.toString().trim()
        )
        apiCall(this, lifecycleScope, { Net.api.createReservation(body) }) {
            toast("Reservasi berhasil dikirim")
            finish()
        }
    }
}
