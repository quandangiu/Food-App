package com.example.login.ViewModel

import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.login.data.Cart
import com.example.login.data.Order
import com.example.login.data.Product
import com.google.firebase.Firebase
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductViewModel : ViewModel() {
    private val database = FirebaseDatabase.getInstance().reference

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct

    private val _cartItems = MutableStateFlow<List<Cart>>(emptyList())
    val cartItems: StateFlow<List<Cart>> = _cartItems


    init {
        fetchProducts()
        fetchCart()
    }

    private fun fetchProducts() {
        val productsRef = database.child("products")
        productsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val productList = mutableListOf<Product>()
                snapshot.children.forEach { dataSnapshot ->
                    val product = dataSnapshot.getValue(Product::class.java)
                    product?.let { productList.add(it) }
                }
                _products.value = productList
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle database error
            }
        })
    }
    fun addProduct(product: Product) {
        viewModelScope.launch {
            val newProductRef = database.child("products").push()
            newProductRef.setValue(product)
        }
    }
    private fun fetchCart() {
        val cartRef = database.child("cart")
        cartRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val cartItemList = mutableListOf<Cart>()
                snapshot.children.forEach { dataSnapshot ->
                    val cartItem = dataSnapshot.getValue(Cart::class.java)
                    cartItem?.let { cartItemList.add(it) }
                }
                _cartItems.value = cartItemList
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle database error
            }
        })
    }

    fun addToCart(cartItem: Cart) {
        val cartRef = database.child("cart")
        cartRef.push().setValue(cartItem)
            .addOnSuccessListener {
                // Handle success
            }
            .addOnFailureListener {
                // Handle failure
            }
    }
    fun updateProduct(product: Product, productId: Int) {
        val productRef = database.child("products").child(productId.toString())
        productRef.setValue(product)
            .addOnSuccessListener {
                // Handle success
            }
            .addOnFailureListener {
                // Handle failure
            }
    }
    fun removeFromCart(itemId: Int) {
        val cartRef = database.child("cart")
        cartRef.orderByChild("id").equalTo(itemId.toDouble()).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (childSnapshot in snapshot.children) {
                    childSnapshot.ref.removeValue()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle database error
            }
        })
    }
    fun removeFromProduct(productId: Int) {
        val productsRef = database.child("products")
        productsRef.orderByChild("id").equalTo(productId.toDouble()).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (childSnapshot in snapshot.children) {
                    childSnapshot.ref.removeValue()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle database error
            }
        })
    }


    fun updateCartItemQuantity(cartItem: Cart, newQuantity: Int) {
        val cartRef = database.child("cart")
        cartRef.orderByChild("id").equalTo(cartItem.id.toDouble()).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                snapshot.children.forEach { dataSnapshot ->
                    dataSnapshot.ref.child("soluong").setValue(newQuantity)
                        .addOnSuccessListener {
                            // Handle success
                        }
                        .addOnFailureListener {
                            // Handle failure
                        }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle database error
            }
        })
    }

    fun getProductByName(productName: String) {
        val productsRef = database.child("products")
        productsRef.orderByChild("name").equalTo(productName)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val product = snapshot.children.firstOrNull()?.getValue(Product::class.java)
                    _selectedProduct.value = product
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle database error
                }
            })
    }


}
