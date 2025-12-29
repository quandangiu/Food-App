package com.example.login.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.login.data.Cart
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch

class CartViewModel : ViewModel() {
    private val database = FirebaseDatabase.getInstance().reference

    fun addToCart(cartItem: Cart) {
        viewModelScope.launch {
            val newCartItemRef = database.child("cart").push()
            newCartItemRef.setValue(cartItem)
        }
    }
}
