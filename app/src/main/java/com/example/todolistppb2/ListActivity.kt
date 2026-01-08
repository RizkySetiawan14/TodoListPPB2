package com.example.todolistppb2

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolistppb2.adapter.ListAdapter
import com.example.todolistppb2.databinding.ActivityListBinding
// PENTING: Import Entity List secara manual agar tidak bentrok dengan List bawaan Kotlin
import com.example.todolistppb2.entity.List
import com.example.todolistppb2.usecases.ListUseCase // Sesuaikan jika namanya ListUsecase atau ListUseCase
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class ListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityListBinding
    private lateinit var listAdapter: ListAdapter
    private lateinit var listUseCase: ListUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Setup Binding
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inisialisasi UseCase
        listUseCase = ListUseCase()

        setupRecyclerView()
        registerEvents()
    }

    // PENTING: Gunakan onResume agar data di-refresh saat kembali dari halaman lain
    override fun onResume() {
        super.onResume()
        initializeData()
    }

    private fun registerEvents() {
        // 1. Tombol Tambah Data
        binding.tombolTambah.setOnClickListener {
            val intent = Intent(this, CreateListActivity::class.java)
            startActivity(intent)
            // JANGAN pakai finish() disini, agar user bisa tekan tombol Back di HP
        }

        // 2. Tombol Logout (Jika ada tombol logout di XML kamu)
        // Jika tidak ada ID logout di XML, hapus bagian ini
        /* binding.btnLogout.setOnClickListener {
            Firebase.auth.signOut()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
        */
    }

    private fun setupRecyclerView() {
        // Disini kita masukkan Logic Edit dan Delete ke dalam Adapter (Sesuai gaya Ferdi)
        listAdapter = ListAdapter(mutableListOf(), object : ListAdapter.ListItemEvents {

            // LOGIC HAPUS (DELETE)
            override fun onDelete(item: List) {
                showDeleteConfirmation(item)
            }

            // LOGIC EDIT
            override fun onEdit(item: List) {
                val intent = Intent(this@ListActivity, EditListActivity::class.java)
                intent.putExtra("id", item.id) // Mengirim ID ke halaman Edit
                startActivity(intent)
            }
        })

        // Setup UI RecyclerView
        binding.container.apply { // Pastikan ID di XML adalah 'container'
            layoutManager = LinearLayoutManager(this@ListActivity)
            adapter = listAdapter
        }
    }

    private fun showDeleteConfirmation(item: List) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Hapus Data")
        builder.setMessage("Yakin ingin menghapus tugas '${item.judul}'?")

        builder.setPositiveButton("Ya") { _, _ ->
            lifecycleScope.launch {
                try {
                    if (item.id != null) {
                        listUseCase.deleteList(item.id)
                        Toast.makeText(this@ListActivity, "Berhasil dihapus", Toast.LENGTH_SHORT).show()
                        initializeData() // Refresh list
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@ListActivity, "Gagal hapus: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        builder.setNeutralButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }

        builder.create().show()
    }

    private fun initializeData() {
        lifecycleScope.launch {
            // Tampilkan Loading, Sembunyikan List
            binding.container.visibility = View.GONE // ID RecyclerView
            binding.loading.visibility = View.VISIBLE // ID ProgressBar

            try {
                // Ambil data
                val data = listUseCase.getList()

                // Update UI
                listAdapter.updateDataSet(data)

                // Sembunyikan Loading, Tampilkan List
                binding.loading.visibility = View.GONE
                binding.container.visibility = View.VISIBLE
            } catch (e: Exception) {
                binding.loading.visibility = View.GONE
                Toast.makeText(this@ListActivity, "Error loading data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}