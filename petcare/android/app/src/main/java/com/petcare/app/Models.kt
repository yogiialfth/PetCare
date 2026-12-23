package com.petcare.app

import java.io.Serializable

data class ApiResponse<T>(val success: Boolean, val message: String?, val data: T?)
data class User(val id: Int, val nama: String, val email: String, val phone: String?, val role: String)
data class AuthData(val token: String, val user: User)
data class Service(
    val id: Int, val nama: String, val kategori: String, val deskripsi: String?,
    val harga: Int, val satuan: String, val fasilitas: String?
) : Serializable
data class Reservation(
    val id: Int, val service_id: Int, val layanan: String?, val nama_pemilik: String,
    val jenis_hewan: String, val nama_hewan: String, val tgl_mulai: String, val tgl_selesai: String,
    val catatan: String?, val total: Int, val status: String
)
data class Customer(val id: Int, val nama: String, val email: String, val phone: String?, val total_reservasi: Int)
data class Stats(val reservasi: Int, val pelanggan: Int, val layanan: Int, val pendapatan: Long)
