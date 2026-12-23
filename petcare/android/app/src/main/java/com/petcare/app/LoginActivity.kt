package com.petcare.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.petcare.app.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var b: ActivityLoginBinding
    private var register = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)
        b.tvSwitch.setOnClickListener { register = !register; render() }
        b.btnSubmit.setOnClickListener { submit() }
        render()
    }

    private fun render() {
        b.tilNama.isVisible = register
        b.tilPhone.isVisible = register
        b.tvTitle.text = if (register) "Buat akun baru" else "Selamat datang kembali"
        b.tilEmail.hint = if (register) "Email" else "Email atau nomor HP"
        b.btnSubmit.text = if (register) "Daftar" else "Masuk"
        b.tvSwitch.text = if (register) "Sudah punya akun? Masuk" else "Belum punya akun? Daftar"
    }

    private fun submit() {
        val email = b.etEmail.text.toString().trim()
        val pw = b.etPassword.text.toString()
        if (email.isEmpty() || pw.isEmpty()) return toast("Lengkapi data terlebih dahulu")
        b.btnSubmit.isEnabled = false
        apiCall(this, lifecycleScope, {
            if (register) Net.api.register(mapOf(
                "nama" to b.etNama.text.toString().trim(), "email" to email,
                "phone" to b.etPhone.text.toString().trim(), "password" to pw))
            else Net.api.login(mapOf("identitas" to email, "password" to pw))
        }) { d ->
            d?.let {
                Net.session.save(it.token, it.user)
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
        b.btnSubmit.postDelayed({ b.btnSubmit.isEnabled = true }, 1500)
    }
}
