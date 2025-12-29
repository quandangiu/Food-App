package com.example.login.data

data class Order(
    val userName: String,
    val items: List<Cart>,
    val totalAmount: Double
)