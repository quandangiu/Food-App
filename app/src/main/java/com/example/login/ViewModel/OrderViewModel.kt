package com.example.login.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.login.data.Order
import com.example.login.data.UserData
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class OrderViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()
    private val _userOrders = MutableStateFlow<List<Order>>(emptyList())
    val userOrders: StateFlow<List<Order>> = _userOrders.asStateFlow()

    fun fetchUserOrders(userName: String) {
        viewModelScope.launch {
            try {
                val querySnapshot = firestore.collection("orders")
                    .whereEqualTo("userName", userName)
                    .get()
                    .await() // Sử dụng await() để đợi kết quả trả về

                val orders = querySnapshot.toObjects(Order::class.java)
                _userOrders.value = orders
            } catch (e: Exception) {
                // Xử lý ngoại lệ khi không thể lấy dữ liệu
                Log.e("OrderViewModel", "Failed to fetch user orders: $e")
            }
        }
    }
}
