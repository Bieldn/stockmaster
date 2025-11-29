package com.example.stockmaster

data class StockItem(
    // Kita kasih nilai default (= "", = 0) agar Firebase tidak error
    var id: String = "",
    var name: String = "",
    var category: String = "",
    var stock: Int = 0,
    var price: Double = 0.0
)