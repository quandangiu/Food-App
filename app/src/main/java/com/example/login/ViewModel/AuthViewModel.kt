package com.example.login.ViewModel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.login.data.Order
import com.example.login.data.UserData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel(private val context: Context) : ViewModel() {

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _fullName = MutableStateFlow("")
    val fullName: StateFlow<String> = _fullName.asStateFlow()

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber.asStateFlow()

    private val _address = MutableStateFlow("")
    val address: StateFlow<String> = _address.asStateFlow()

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Empty)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _loginState = MutableStateFlow(false)
    val loginState: StateFlow<Boolean> = _loginState.asStateFlow()

    private val _registeredRole = MutableStateFlow("")
    val registeredRole: StateFlow<String> = _registeredRole.asStateFlow()

    private val _userProfile = MutableStateFlow<UserData?>(null)
    val userProfile: StateFlow<UserData?> = _userProfile.asStateFlow()

    private val _userList = MutableStateFlow<List<UserData>>(emptyList())
    val userList: StateFlow<List<UserData>> = _userList.asStateFlow()

    private val _orderList = MutableStateFlow<List<Order>>(emptyList())
    val orderList: StateFlow<List<Order>> = _orderList.asStateFlow()


    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val realtimeDatabase = FirebaseDatabase.getInstance()

    fun updateUserName(newName: String) {
        _userName.value = newName
    }

    fun updatePassword(newPassword: String) {
        _password.value = newPassword
    }

    fun updateFullName(newFullName: String) {
        _fullName.value = newFullName
    }

    fun updatePhoneNumber(newPhoneNumber: String) {
        _phoneNumber.value = newPhoneNumber
    }

    fun updateAddress(newAddress: String) {
        _address.value = newAddress
    }

    fun signUp() {
        viewModelScope.launch {
            try {
                _uiState.value = AuthUiState.Loading
                val authResult = auth.createUserWithEmailAndPassword(userName.value, password.value).await()
                val userId = authResult.user?.uid
                if (userId != null) {
                    val userRef = realtimeDatabase.getReference("users")
                    val maxId = userRef.orderByKey().limitToLast(1).get().await().children.firstOrNull()?.child("id")?.getValue(Int::class.java) ?: 0
                    val newId = maxId + 1

                    val userData = UserData(
                        id = newId,
                        fullName = fullName.value,
                        userName = userName.value,
                        email = userName.value,
                        phoneNumber = phoneNumber.value,
                        address = address.value,
                        password = password.value,
                        role = "user"
                    )

                    val firestoreDeferred = async {
                        firestore.collection("users").document(userId).set(userData).await()
                    }
                    val realtimeDatabaseDeferred = async {
                        val realtimeDatabaseReference = realtimeDatabase.getReference("users").push()
                        realtimeDatabaseReference.setValue(userData).await()
                    }

                    awaitAll(firestoreDeferred, realtimeDatabaseDeferred)

                    _uiState.value = AuthUiState.Success
                    _loginState.value = true
                    Toast.makeText(context, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                } else {
                    throw Exception("User ID is null")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Đã xảy ra lỗi không mong muốn")
                Toast.makeText(context, "Đăng ký không thành công: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("AuthViewModel", "SignUp Error: ${e.message}")
            }
        }
    }

    fun signIn() {
        viewModelScope.launch {
            try {
                _uiState.value = AuthUiState.Loading
                val authResult = auth.signInWithEmailAndPassword(userName.value, password.value).await()
                val userId = authResult.user?.uid

                if (userId != null) {
                    val userDoc = firestore.collection("users").document(userId).get().await()
                    val registeredRole = userDoc.getString("role") ?: "user"
                    _registeredRole.value = registeredRole

                    val userProfileData = userDoc.toObject(UserData::class.java)
                    //val userOders = userDoc.toObject(UserData::class.java)
                    _userProfile.value = userProfileData

                    if (registeredRole == "user") {
                        _uiState.value = AuthUiState.Success
                        _loginState.value = true
                        Toast.makeText(context, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                    } else if (registeredRole == "admin") {
                        _uiState.value = AuthUiState.Success
                        _loginState.value = true
                        Toast.makeText(context, "Đăng nhập thành công với vai trò Admin!", Toast.LENGTH_SHORT).show()
                    } else {
                        throw Exception("Vai trò không được xác định")
                    }
                } else {
                    throw Exception("User ID is null")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Đã xảy ra lỗi không mong muốn")
                Toast.makeText(context, "Đăng nhập không thành công: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("AuthViewModel", "SignIn Error: ${e.message}")
            }
        }
    }
    fun updateUserProfile(userProfile: UserData) {
        viewModelScope.launch {
            try {
                val userId = auth.currentUser?.uid
                if (userId != null) {
                    val firestoreDeferred = async {
                        firestore.collection("users").document(userId).set(userProfile).await()
                    }
                    val realtimeDatabaseDeferred = async {
                        val userRef = realtimeDatabase.getReference("users").orderByChild("userName").equalTo(userProfile.userName).get().await()
                        val userKey = userRef.children.firstOrNull()?.key ?: throw Exception("User not found")
                        realtimeDatabase.getReference("users").child(userKey).setValue(userProfile).await()
                    }
                    awaitAll(firestoreDeferred, realtimeDatabaseDeferred)
                    Toast.makeText(context, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                } else {
                    throw Exception("User not authenticated")
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error updating profile: ${e.message}")
                Toast.makeText(context, "Error updating profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    fun getUsersFromFirebase() {
        viewModelScope.launch {
            try {
                val userList = mutableListOf<UserData>()
                val userRef = realtimeDatabase.getReference("users")
                userRef.addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        for (userSnapshot in snapshot.children) {
                            val user = userSnapshot.getValue(UserData::class.java)
                            user?.let {
                                userList.add(it)
                            }
                        }
                        // Sau khi lấy danh sách người dùng, gửi nó đến Composable để hiển thị
                        _userList.value = userList
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.e("AuthViewModel", "Error getting users from Firebase: ${error.message}")
                        Toast.makeText(context, "Error getting users from Firebase", Toast.LENGTH_SHORT).show()
                    }
                })
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error getting users from Firebase: ${e.message}")
                Toast.makeText(context, "Error getting users from Firebase: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    fun getOrdersFromFirebase() {
        try {
            val orderList = mutableListOf<Order>()
            val orderRef = realtimeDatabase.getReference("rders")

            orderRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (orderSnapshot in snapshot.children) {
                        val order = orderSnapshot.getValue(Order::class.java)
                        order?.let {
                            orderList.add(it)
                        }
                    }
                    // Sau khi lấy danh sách người dùng, gửi nó đến Composable để hiển thị
                    _orderList.value = (orderList)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("AuthViewModel", "Error getting users from Firebase: ${error.message}")
                    Toast.makeText(context, "Error getting users from Firebase", Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            Log.e("AuthViewModel", "Error getting users from Firebase: ${e.message}")
            Toast.makeText(context, "Error getting users from Firebase: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }





    fun logout() {
        auth.signOut()
        _loginState.value = false
        _registeredRole.value = ""
        _userProfile.value = null
    }


}
sealed class AuthUiState {
    object Empty : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}
