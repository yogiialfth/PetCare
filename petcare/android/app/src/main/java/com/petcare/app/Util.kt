package com.petcare.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

fun Number.rupiah(): String = "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(this)
fun String.cap() = replaceFirstChar { it.uppercase() }
fun Context.toast(m: String?) = Toast.makeText(this, m ?: "", Toast.LENGTH_SHORT).show()

/** Memanggil API di coroutine; menampilkan pesan jika gagal. */
fun <T> apiCall(ctx: Context, scope: CoroutineScope, block: suspend () -> ApiResponse<T>, ok: (T?) -> Unit) {
    scope.launch {
        try {
            val r = block()
            if (r.success) ok(r.data) else ctx.toast(r.message)
        } catch (e: Exception) {
            ctx.toast("Tidak dapat terhubung ke server")
        }
    }
}

fun Activity.logout() {
    Net.session.clear()
    startActivity(Intent(this, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
}

fun openDetail(c: Context, s: Service) =
    c.startActivity(Intent(c, DetailActivity::class.java).putExtra("svc", s))

/** Mengembalikan (label, warna latar, warna teks) untuk status reservasi. */
fun statusInfo(s: String): Triple<String, Int, Int> = when (s) {
    "menunggu" -> Triple("Menunggu Konfirmasi", Color.parseColor("#FBE9C6"), Color.parseColor("#6B4A0E"))
    "diterima" -> Triple("Diterima", Color.parseColor("#DCEBDD"), Color.parseColor("#2F5A36"))
    "berlangsung" -> Triple("Sedang Berlangsung", Color.parseColor("#D6E6F0"), Color.parseColor("#1F4E6B"))
    else -> Triple("Selesai", Color.parseColor("#E7E3DA"), Color.parseColor("#4A453D"))
}

fun formDialog(ctx: Context, title: String, hints: List<String>, init: List<String> = emptyList(), onOk: (List<String>) -> Unit) {
    val box = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(56, 24, 56, 0) }
    val fields = hints.mapIndexed { i, h ->
        EditText(ctx).apply { hint = h; setText(init.getOrNull(i) ?: "") }.also { box.addView(it) }
    }
    MaterialAlertDialogBuilder(ctx).setTitle(title).setView(box)
        .setPositiveButton("Simpan") { _, _ -> onOk(fields.map { it.text.toString().trim() }) }
        .setNegativeButton("Batal", null).show()
}
