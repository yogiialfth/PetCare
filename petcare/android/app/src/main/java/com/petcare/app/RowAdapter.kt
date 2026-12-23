package com.petcare.app

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import kotlin.properties.Delegates

data class Row(
    val title: String, val sub: String, val trail: String,
    val pill: String? = null, val pillBg: Int = 0, val pillFg: Int = 0,
    val action: String? = null, val onAction: (() -> Unit)? = null,
    val onClick: (() -> Unit)? = null
)

/** Satu adapter untuk semua daftar (layanan, reservasi, pelanggan, jadwal). */
class RowAdapter : RecyclerView.Adapter<RowAdapter.VH>() {
    var rows: List<Row> by Delegates.observable(emptyList()) { _, _, _ -> notifyDataSetChanged() }

    class VH(v: View) : RecyclerView.ViewHolder(v)

    override fun onCreateViewHolder(p: ViewGroup, t: Int) =
        VH(LayoutInflater.from(p.context).inflate(R.layout.item_row, p, false))

    override fun getItemCount() = rows.size

    override fun onBindViewHolder(h: VH, i: Int) {
        val r = rows[i]
        val v = h.itemView
        v.findViewById<TextView>(R.id.tvTitle).text = r.title
        v.findViewById<TextView>(R.id.tvSub).text = r.sub
        v.findViewById<TextView>(R.id.tvTrail).text = r.trail
        val pill = v.findViewById<TextView>(R.id.tvPill)
        pill.isVisible = r.pill != null
        if (r.pill != null) {
            pill.text = r.pill
            pill.backgroundTintList = ColorStateList.valueOf(r.pillBg)
            pill.setTextColor(r.pillFg)
        }
        val btn = v.findViewById<MaterialButton>(R.id.btnAction)
        btn.isVisible = r.action != null
        btn.text = r.action
        btn.setOnClickListener { r.onAction?.invoke() }
        v.setOnClickListener { r.onClick?.invoke() }
    }
}
