package com.example.stockmaster

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.stockmaster.databinding.ItemStockBinding
import java.text.NumberFormat
import java.util.Locale

class StockAdapter(private val stockList: ArrayList<StockItem>) :
    RecyclerView.Adapter<StockAdapter.StockViewHolder>() {

    // Ini adalah "Kabel" untuk mengirim data barang yang diklik ke Dashboard
    var onItemClick: ((StockItem) -> Unit)? = null

    class StockViewHolder(val binding: ItemStockBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): StockViewHolder {
        val binding = ItemStockBinding.inflate(LayoutInflater.from(viewGroup.context), viewGroup, false)
        return StockViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StockViewHolder, position: Int) {
        val item = stockList[position]
        holder.binding.apply {
            tvItemName.text = item.name
            tvCategory.text = item.category
            tvStock.text = "Stok: ${item.stock}"

            val formatRp = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            tvPrice.text = formatRp.format(item.price)

            // SAAT KARTU DIKLIK:
            root.setOnClickListener {
                onItemClick?.invoke(item) // Kirim barang ini ke DashboardActivity
            }
        }
    }

    override fun getItemCount() = stockList.size
}