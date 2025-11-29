package com.example.stockmaster

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.stockmaster.databinding.ActivityMainMenuBinding
import com.google.firebase.auth.FirebaseAuth

class MainMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainMenuBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()

        auth = FirebaseAuth.getInstance()
        binding.tvWelcome.text = "Halo, ${auth.currentUser?.email}"

        // KLIK STOK BARANG
        binding.cardStock.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

        // KLIK INFO
        binding.cardInfo.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Tentang Aplikasi")
                .setMessage("Stock Master v1.0\nCreated by: You (Professional Dev)")
                .setPositiveButton("Keren", null)
                .show()
        }

        // KLIK LOGOUT
        binding.cardLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}