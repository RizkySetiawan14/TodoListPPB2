package com.example.todolistppb2

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.todolistppb2.databinding.ActivityCreateListBinding // Sesuaikan jika nama layout xml beda
import com.example.todolistppb2.entity.List
import com.example.todolistppb2.usecases.ListUseCase
import kotlinx.coroutines.launch

class CreateListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateListBinding
    private lateinit var listUseCase: ListUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inisialisasi Binding
        binding = ActivityCreateListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        listUseCase = ListUseCase()
        registerEvents()
    }

    private fun registerEvents() {

        binding.tombolTambah.setOnClickListener {
            saveDataToFirestore()
        }
    }

    private fun saveDataToFirestore() {
        val judulInput = binding.inputJudul.text.toString() // Sesuaikan ID binding kamu
        val ketInput = binding.inputKet.text.toString()

        if (judulInput.isEmpty()) {
            Toast.makeText(this, "Judul tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val list = List(
            id = null.toString(),
            judul = judulInput,
            ket = ketInput
        )

        lifecycleScope.launch {
            try {
                // DEBUGGING LOG: Cek sebelum kirim
                android.util.Log.e("DEBUG_FIREBASE", "Sedang mencoba mengirim data: $judulInput")

                // Panggil UseCase
                val result = listUseCase.createList(list)

                // DEBUGGING LOG: Jika sampai sini, berarti sukses (menurut aplikasi)
                android.util.Log.e("DEBUG_FIREBASE", "SUKSES! Data tersimpan dengan ID: ${result.id}")
                android.util.Log.e("DEBUG_FIREBASE", "Cek Collection bernama 'todo' di Firebase Console sekarang!")

                Toast.makeText(this@CreateListActivity, "Data berhasil ditambahkan", Toast.LENGTH_LONG).show()
                toMainActivity() // Kembali ke ListActivity
            } catch (e: Exception) {
                // DEBUGGING LOG: Jika Error
                android.util.Log.e("DEBUG_FIREBASE", "GAGAL TOTAL: ${e.message}")
                e.printStackTrace() // Cetak error lengkap di Logcat

                Toast.makeText(this@CreateListActivity, "Gagal simpan: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun toMainActivity() {

        val intent = Intent(this, MainActivity::class.java)

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        finish()
    }
}