package com.example.todolistppb2

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.lifecycleScope
import com.example.todolistppb2.databinding.ActivityMainBinding
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    // 1. Variabel Global (Sama)
    private lateinit var binding: ActivityMainBinding // Saya ubah jadi binding agar standar
    private lateinit var credentialManager: CredentialManager
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Setup Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inisialisasi Firebase & Credential Manager
        credentialManager = CredentialManager.create(this)
        auth = Firebase.auth

        registerEvents()
    }

    // 2. Logic Cek Login Otomatis (Gaya Ferdi)
    override fun onStart() {
        super.onStart()
        if (auth.currentUser != null) {
            toListActivity()
        }
    }

    // 3. Register Event Click
    private fun registerEvents() {
        binding.tombolLoginGoogle.setOnClickListener {
            lifecycleScope.launch {
                val request = prepareRequest()
                loginByGoogle(request)
            }
        }
    }

    // 4. Menyiapkan Request (Gaya Ferdi: Dipisah agar rapi)
    private fun prepareRequest(): GetCredentialRequest {
        // PERHATIAN: Gunakan default_web_client_id.
        // String ini otomatis ada jika kamu sudah build project dgn google-services.json
        // Jika merah, ganti manual dengan "KODE_CLIENT_ID_PANJANG_DARI_FIREBASE"
        val serverClientId = getString(R.string.firebase_client_id)

        val googleIdOption = GetGoogleIdOption
            .Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(serverClientId)
            .build()

        return GetCredentialRequest
            .Builder()
            .addCredentialOption(googleIdOption)
            .build()
    }

    // 5. Eksekusi Login ke Google (Gaya Ferdi: Error handling lebih spesifik)
    private suspend fun loginByGoogle(request: GetCredentialRequest) {
        try {
            val result = credentialManager.getCredential(
                context = this,
                request = request
            )

            val credential = result.credential
            // Mengambil Token ID dari hasil login
            val idToken = GoogleIdTokenCredential.createFrom(credential.data)

            // Lanjut login ke Firebase
            firebaseLoginCallback(idToken.idToken)

        } catch (exc: NoCredentialException) {
            // Ini logic Ferdi: Menangani jika user menekan tombol 'Back' / Batal saat milih akun
            Toast.makeText(this, "Login dibatalkan", Toast.LENGTH_SHORT).show()
        } catch (exc: Exception) {
            // Error lain
            Toast.makeText(this, "Login gagal: ${exc.message}", Toast.LENGTH_LONG).show()
        }
    }

    // 6. Tukar Token Google dengan Akses Firebase (Gaya Ferdi)
    private fun firebaseLoginCallback(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Login Berhasil", Toast.LENGTH_SHORT).show()
                    toListActivity()
                } else {
                    Toast.makeText(this, "Login Gagal di Firebase", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // Navigasi ke Halaman Utama (ListActivity)
    private fun toListActivity() {
        val intent = Intent(this, ListActivity::class.java)
        startActivity(intent)
        finish()
    }
}