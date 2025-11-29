package com.example.stockmaster

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.stockmaster.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth // 1. Variabel Firebase Auth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        // 2. Siapkan Firebase Auth
        auth = FirebaseAuth.getInstance()

        // 3. Cek Otomatis: Kalau user sudah login, langsung lempar ke Dashboard
        if (auth.currentUser != null) {
            goToDashboard()
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()

            // Firebase butuh Email & Password, jadi pastikan input tidak kosong
            if (email.isNotEmpty() && password.isNotEmpty()) {
                performLogin(email, password)
            } else {
                Toast.makeText(this, "Email dan Password harus diisi!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun performLogin(email: String, pass: String) {
        // Coba LOGIN dulu
        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Login Berhasil!", Toast.LENGTH_SHORT).show()
                    goToDashboard()
                } else {
                    // Jika Login Gagal (misal akun belum ada), kita otomatis buatkan akun (REGISTER)
                    performRegister(email, pass)
                }
            }
    }

    private fun performRegister(email: String, pass: String) {
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Akun Baru Dibuat & Login!", Toast.LENGTH_SHORT).show()
                    goToDashboard()
                } else {
                    // Jika Register juga gagal (misal password kurang dari 6 karakter / format email salah)
                    Toast.makeText(this, "Gagal: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun goToDashboard() {
        val intent = Intent(this, MainMenuActivity::class.java) // Ganti Dashboard jadi MainMenu
        startActivity(intent)
        finish()
    }
}