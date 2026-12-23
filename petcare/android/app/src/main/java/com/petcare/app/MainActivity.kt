package com.petcare.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.petcare.app.databinding.ActivityMainBinding

/** Dipakai bersama oleh pelanggan dan admin; menu bawah mengikuti role dari server. */
class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        val admin = Net.session.role == "admin"
        b.nav.inflateMenu(if (admin) R.menu.menu_admin else R.menu.menu_customer)
        b.nav.setOnItemSelectedListener { show(it.itemId); true }
        if (savedInstanceState == null) show(b.nav.menu.getItem(0).itemId)
    }

    fun open(id: Int) { b.nav.selectedItemId = id }

    private fun show(id: Int) {
        val f: Fragment = when (id) {
            R.id.nav_home -> HomeFragment()
            R.id.nav_services -> ListFragment.new("services")
            R.id.nav_reservations -> ListFragment.new("reservations")
            R.id.nav_profile -> ProfileFragment()
            R.id.nav_dash -> DashboardFragment()
            R.id.nav_a_res -> ListFragment.new("a_reservasi")
            R.id.nav_a_svc -> ListFragment.new("a_layanan")
            R.id.nav_a_cus -> ListFragment.new("a_pelanggan")
            R.id.nav_a_jad -> ListFragment.new("a_jadwal")
            else -> return
        }
        supportFragmentManager.beginTransaction().replace(R.id.container, f).commit()
    }
}
