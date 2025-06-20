package com.lastdance.smartpdam.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.lastdance.smartpdam.R
import com.lastdance.smartpdam.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        firebaseAuth = FirebaseAuth.getInstance()

        setContentView(binding.root)
        enableEdgeToEdge()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Ambil nama dari Intent
        val namaUser = intent.getStringExtra("namaUser")

        // Jika ada nama, simpan ke SharedPreferences
        namaUser?.let {
            val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            sharedPref.edit().putString("namaUser", it).apply()
        }

        // Ambil dari SharedPreferences (untuk jaga-jaga jika app dibuka ulang)
        val sharedPref = getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val savedName = sharedPref.getString("namaUser", "Pengguna")

        // Tampilkan di TextView
        binding.namaUser.text = "Halo, $savedName"

        // Tambahkan tombol logout (jika ingin)
        binding.buttonBack.setOnClickListener {
            firebaseAuth.signOut()

            // Hapus session
            sharedPref.edit().clear().apply()

            Toast.makeText(this, "Berhasil logout", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
