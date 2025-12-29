package com.example.login.data

data class Cart(
    var id: Int=0, // Sử dụng Int thay vì String để dễ dàng tăng tự động
    val name: String = "",
    val soluong: Int = 0,
    val gia: Double = 0.0,
    val imageUrl: String = "",
)