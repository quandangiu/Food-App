package com.example.login.data



data class Product(
    var id: Int=0, // Sử dụng Int thay vì String để dễ dàng tăng tự động
    val name: String = "",
    var soluong: Int = 0,
    val gia: Double = 0.0,
    val mota: String = "",
    val imageUrl: String ="",
)