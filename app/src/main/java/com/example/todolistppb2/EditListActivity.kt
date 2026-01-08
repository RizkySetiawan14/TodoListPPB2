package com.example.todolistppb2

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.todolistppb2.databinding.ActivityEditListBinding
import com.example.todolistppb2.entity.List // PENTING: Import manual agar tidak error
import com.example.todolistppb2.usecases.ListUseCase
import kotlinx.coroutines.launch

class EditListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditListBinding
    private lateinit var listUseCase: ListUseCase
    private var idToEdit: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Setup Binding
        binding = ActivityEditListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Ambil ID yang dikirim dari ListActivity
        // Pastikan key-nya "id", sesuai yang ditulis di ListActivity
        idToEdit = intent.getStringExtra("id")

        listUseCase = ListUseCase()
        registerEvents()

        // Load data saat pertama kali dibuka
        loadData()
    }

    private fun loadData() {
        if (idToEdit == null) {
            displayMessage("ID tidak ditemukan")
            return
        }

        lifecycleScope.launch {
            try {
                // Ambil data berdasarkan ID lewat UseCase
                val item = listUseCase.getListById(idToEdit!!)

                if (item != null) {
                    // Masukkan data lama ke EditText
                    binding.inputJudul.setText(item.judul)
                    binding.inputKet.setText(item.ket)
                } else {
                    displayMessage("Data tidak ditemukan di database")
                    toListActivity()
                }
            } catch (e: Exception) {
                displayMessage("Gagal memuat data: ${e.message}")
            }
        }
    }

    private fun registerEvents() {
        binding.tombolEdit.setOnClickListener {
            val judulBaru = binding.inputJudul.text.toString()
            val ketBaru = binding.inputKet.text.toString()

            if (idToEdit != null) {
                val dataUpdate = List(
                    id = this.idToEdit!!, // ID lama tetap dipakai
                    judul = judulBaru,
                    ket = ketBaru
                )
                updateData(dataUpdate)
            }
        }
    }

    private fun updateData(list: List) {
        lifecycleScope.launch {
            try {
                listUseCase.updateList(list)
                displayMessage("Berhasil memperbarui data")
                toListActivity()
            } catch (e: Exception) {
                displayMessage("Gagal update: ${e.message}")
            }
        }
    }

    private fun toListActivity() {
        val intent = Intent(this, ListActivity::class.java)
        // Flag agar tidak menumpuk activity (clear stack)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        finish()
    }

    private fun displayMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}