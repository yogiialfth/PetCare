package com.petcare.app

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface Api {
    @POST("api.php?action=login") suspend fun login(@Body b: Map<String, String>): ApiResponse<AuthData>
    @POST("api.php?action=register") suspend fun register(@Body b: Map<String, String>): ApiResponse<AuthData>
    @GET("api.php?action=services") suspend fun services(): ApiResponse<List<Service>>
    @POST("api.php?action=create_reservation") suspend fun createReservation(@Body b: Map<String, String>): ApiResponse<Any>
    @GET("api.php?action=my_reservations") suspend fun myReservations(): ApiResponse<List<Reservation>>
    @POST("api.php?action=update_profile") suspend fun updateProfile(@Body b: Map<String, String>): ApiResponse<User>
    // Admin
    @GET("api.php?action=stats") suspend fun stats(): ApiResponse<Stats>
    @GET("api.php?action=all_reservations") suspend fun allReservations(): ApiResponse<List<Reservation>>
    @GET("api.php?action=jadwal") suspend fun jadwal(): ApiResponse<List<Reservation>>
    @GET("api.php?action=customers") suspend fun customers(): ApiResponse<List<Customer>>
    @POST("api.php?action=update_status") suspend fun updateStatus(@Body b: Map<String, String>): ApiResponse<Any>
    @POST("api.php?action=service_save") suspend fun serviceSave(@Body b: Map<String, String>): ApiResponse<Any>
    @POST("api.php?action=service_delete") suspend fun serviceDelete(@Body b: Map<String, String>): ApiResponse<Any>
}

class Session(c: Context) {
    private val p = c.getSharedPreferences("petcare", Context.MODE_PRIVATE)
    val token get() = p.getString("token", "") ?: ""
    val nama get() = p.getString("nama", "") ?: ""
    val email get() = p.getString("email", "") ?: ""
    val phone get() = p.getString("phone", "") ?: ""
    val role get() = p.getString("role", "") ?: ""
    fun save(t: String, u: User) {
        p.edit().putString("token", t).putString("nama", u.nama).putString("email", u.email)
            .putString("phone", u.phone ?: "").putString("role", u.role).apply()
    }
    fun clear() = p.edit().clear().apply()
}

object Net {
    // ======================================================================
    // GANTI sesuai lokasi server (wajib diakhiri tanda "/"):
    //  - Emulator + XAMPP di PC  : http://10.0.2.2/petcare_api/
    //  - HP asli satu WiFi       : http://192.168.x.x/petcare_api/   (IP komputer)
    //  - Server online (hosting) : https://domainanda.com/petcare_api/
    // ======================================================================
    const val BASE_URL = "http://10.0.2.2/petcare_api/"

    lateinit var session: Session
    fun init(c: Context) { session = Session(c) }

    val api: Api by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor { ch ->
                ch.proceed(ch.request().newBuilder().header("X-Token", session.token).build())
            }
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .build()
        Retrofit.Builder().baseUrl(BASE_URL).client(client)
            .addConverterFactory(GsonConverterFactory.create()).build().create(Api::class.java)
    }
}
