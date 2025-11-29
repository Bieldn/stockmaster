package com.example.stockmaster

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView // Import Search View
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.stockmaster.databinding.ActivityDashboardBinding
import com.example.stockmaster.databinding.DialogAddStockBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.NumberFormat
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var stockAdapter: StockAdapter

    // Kita butuh 2 List: List asli (lengkap) & List yang ditampilkan (hasil filter)
    private var fullStockList = ArrayList<StockItem>()
    private var displayStockList = ArrayList<StockItem>()

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Setup Toolbar Back Button
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()

        // Load data
        val userId = auth.currentUser?.uid
        if (userId != null) loadDataFromFirestore(userId)

        setupListeners()
        setupSearch() // Setup Pencarian
    }

    private fun setupRecyclerView() {
        // Adapter menggunakan displayStockList (yang bisa berubah-ubah isinya)
        stockAdapter = StockAdapter(displayStockList)
        binding.rvStocks.apply {
            layoutManager = LinearLayoutManager(this@DashboardActivity)
            adapter = stockAdapter
        }

        stockAdapter.onItemClick = { selectedItem ->
            showStockDialog(selectedItem)
        }
    }

    private fun loadDataFromFirestore(userId: String) {
        db.collection("users").document(userId).collection("stocks")
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { value, error ->
                if (error != null) return@addSnapshotListener
                if (value != null) {
                    fullStockList.clear()
                    var totalAsset = 0.0 // Variabel hitung total

                    for (document in value) {
                        val item = document.toObject(StockItem::class.java)
                        item.id = document.id

                        fullStockList.add(item)

                        // Hitung: Stok x Harga
                        totalAsset += (item.stock * item.price)
                    }

                    // Update Tampilan Total Aset
                    val formatRp = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
                    binding.tvTotalAsset.text = formatRp.format(totalAsset)

                    // Awal load, tampilkan semua data
                    filterList("")
                }
            }
    }

    // FUNGSI PENCARIAN
    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterList(newText ?: "")
                return true
            }
        })
    }

    // LOGIKA FILTER LIST
    private fun filterList(query: String) {
        displayStockList.clear()
        if (query.isEmpty()) {
            displayStockList.addAll(fullStockList)
        } else {
            val lowerQuery = query.lowercase()
            for (item in fullStockList) {
                // Cari berdasarkan Nama ATAU Kategori
                if (item.name.lowercase().contains(lowerQuery) ||
                    item.category.lowercase().contains(lowerQuery)) {
                    displayStockList.add(item)
                }
            }
        }
        stockAdapter.notifyDataSetChanged()
    }

    private fun setupListeners() {
        binding.fabAdd.setOnClickListener { showStockDialog(null) }
    }

    // ... (FUNGSI showStockDialog SAMA PERSIS SEPERTI SEBELUMNYA, TIDAK PERLU DIUBAH) ...
    // Copy paste fungsi showStockDialog dari kode sebelumnya ke sini
    private fun showStockDialog(itemToEdit: StockItem?) {
        val dialogBinding = DialogAddStockBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setCancelable(true)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val userId = auth.currentUser?.uid ?: return

        // --- CEK MODE: APAKAH EDIT ATAU TAMBAH? ---
        if (itemToEdit != null) {
            // MODE EDIT: Isi form dengan data lama
            dialogBinding.tvTitle.text = "Edit Barang"
            dialogBinding.btnSave.text = "Update Data"
            dialogBinding.btnDelete.visibility = View.VISIBLE // Munculkan tombol hapus

            dialogBinding.etItemName.setText(itemToEdit.name)
            dialogBinding.etCategory.setText(itemToEdit.category)
            dialogBinding.etStock.setText(itemToEdit.stock.toString())
            dialogBinding.etPrice.setText(itemToEdit.price.toString()) // (Opsional: ubah ke format angka biasa)
        } else {
            // MODE TAMBAH: Form bersih, tombol hapus hilang
            dialogBinding.tvTitle.text = "Tambah Barang"
            dialogBinding.btnSave.text = "Simpan Data"
            dialogBinding.btnDelete.visibility = View.GONE
        }

        // --- LOGIKA TOMBOL SIMPAN / UPDATE ---
        dialogBinding.btnSave.setOnClickListener {
            val name = dialogBinding.etItemName.text.toString()
            val category = dialogBinding.etCategory.text.toString()
            val stockStr = dialogBinding.etStock.text.toString()
            val priceStr = dialogBinding.etPrice.text.toString()

            if (name.isNotEmpty() && stockStr.isNotEmpty() && priceStr.isNotEmpty()) {
                val data = hashMapOf(
                    "name" to name,
                    "category" to if(category.isEmpty()) "General" else category,
                    "stock" to stockStr.toInt(),
                    "price" to priceStr.toDouble()
                )

                if (itemToEdit == null) {
                    // LOGIKA TAMBAH BARU (ADD)
                    db.collection("users").document(userId).collection("stocks")
                        .add(data)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Berhasil Ditambah", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                        }
                } else {
                    // LOGIKA UPDATE (SET) - Pakai ID barang yang sedang diedit
                    db.collection("users").document(userId).collection("stocks")
                        .document(itemToEdit.id) // <--- KUNCI UPDATE ADA DI SINI
                        .set(data) // Timpa data lama dengan data baru
                        .addOnSuccessListener {
                            Toast.makeText(this, "Berhasil Diupdate", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                        }
                }
            }
        }

        // --- LOGIKA TOMBOL HAPUS ---
        dialogBinding.btnDelete.setOnClickListener {
            if (itemToEdit != null) {
                // Konfirmasi Hapus biar gak kepencet
                AlertDialog.Builder(this)
                    .setTitle("Hapus Barang?")
                    .setMessage("Yakin ingin menghapus ${itemToEdit.name}?")
                    .setPositiveButton("Ya, Hapus") { _, _ ->
                        // EKSEKUSI HAPUS KE FIREBASE
                        db.collection("users").document(userId).collection("stocks")
                            .document(itemToEdit.id) // <--- KUNCI HAPUS ADA DI SINI
                            .delete()
                            .addOnSuccessListener {
                                Toast.makeText(this, "Barang Dihapus", Toast.LENGTH_SHORT).show()
                                dialog.dismiss()
                            }
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }

        dialog.show()
    }
}