package com.example.login.Theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.login.R
import com.example.login.Screen
import com.example.login.ViewModel.AuthViewModel
import com.example.login.data.Order
import com.example.login.data.UserData
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogoutClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onHomeClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onProfileClick: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    val userName by authViewModel.userName.collectAsState()
    val userProfile by authViewModel.userProfile.collectAsState()

    var orders by remember { mutableStateOf(emptyList<Order>()) }
    var showDialog by remember { mutableStateOf(false) }
    var showOrdersDialog by remember { mutableStateOf(false) }

    LaunchedEffect(userName) {
        authViewModel.signIn()
        fetchUserOrders(userName ?: "") { fetchedOrders ->
            orders = fetchedOrders
        }
    }

    if (showDialog) {
        EditProfileDialog(
            userProfile = userProfile,
            onDismiss = { showDialog = false },
            onSave = { /* Handle save */ }
        )
    }

    if (showOrdersDialog) {
        ViewOrdersDialog(
            orders = orders,
            onDismiss = { showOrdersDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            )
        },
        bottomBar = {
            BottomNavigationBar(
                onHomeClick = onHomeClick,
                onFavoritesClick = onFavoritesClick,
                onProfileClick = onProfileClick
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White, Color(0xFFE0F7FA))
                    )
                )
                .padding(16.dp)
        ) {
            if (userProfile != null) {
                Avatar()
                Spacer(modifier = Modifier.height(16.dp))
                UserName(userProfile!!.fullName)
                Spacer(modifier = Modifier.height(8.dp))
                ProfileMenuItem("View Profile") { showDialog = true }
                ProfileMenuItem("Change Password", onChangePasswordClick)
                ProfileMenuItem("Logout", onLogoutClick)
                ProfileMenuItem("View Orders") { showOrdersDialog = true }
                Spacer(modifier = Modifier.height(16.dp))
            } else {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

fun fetchUserOrders(userName: String, onOrdersFetched: (List<Order>) -> Unit) {
    val firestore = FirebaseFirestore.getInstance()
    firestore.collection("orders")
        .whereEqualTo("userName", userName)
        .get()
        .addOnSuccessListener { result ->
            val orders = result.toObjects(Order::class.java)
            onOrdersFetched(orders)
        }
        .addOnFailureListener { exception ->
            // Xử lý ngoại lệ khi không thể lấy dữ liệu
        }
}

@Composable
fun ViewOrdersDialog(
    orders: List<Order>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
        title = { Text("View Orders") },
        text = {
            LazyColumn {
                items(orders) { order ->
                    OrderItem(order)
                    Spacer(modifier = Modifier.height(8.dp)) // Thêm khoảng trắng giữa các đơn hàng
                }
            }
        }
    )
}

@Composable
fun OrderItem(order: Order) {
    Column {
        Text("User Name: ${order.userName}", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Total Amount: ${order.totalAmount}", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))

        // Hiển thị thông tin chi tiết về các mặt hàng trong đơn hàng
        order.items.forEach { item ->
            Text("${item.name}: ${item.soluong} x ${item.gia}")
        }
    }
}

@Composable
fun EditProfileDialog(
    userProfile: UserData?,
    onDismiss: () -> Unit,
    onSave: (UserData) -> Unit
) {
    if (userProfile != null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = { onSave(userProfile) }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            },
            title = { Text("Edit Profile") },
            text = {
                Column {
                    OutlinedTextField(
                        value = userProfile.fullName,
                        onValueChange = { /* Handle change */ },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = userProfile.address,
                        onValueChange = { /* Handle change */ },
                        label = { Text(text = "Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = userProfile.phoneNumber,
                        onValueChange = { /* Handle change */ },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = userProfile.email,
                        onValueChange = { /* Handle change */ },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }
}

@Composable
fun Avatar() {
    Image(
        painter = painterResource(id = R.drawable.logo1),
        contentDescription = "Avatar",
        modifier = Modifier
            .size(120.dp)
            .clip(shape = CircleShape)
    )
}

@Composable
fun UserName(name: String) {
    Text(text = name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
}

@Composable
fun ProfileMenuItem(text: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(text = text, fontSize = 16.sp)
    }
}

@Composable
fun BottomNavigationBar(
    onHomeClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    NavigationBar(
        containerColor = Color(0xFFF1F1F1),
        contentColor = Color.White
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = false,
            onClick = onHomeClick
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = "Cart") },
            label = { Text("Cart") },
            selected = false,
            onClick = onFavoritesClick
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            selected = false,
            onClick = onProfileClick
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen(
        onLogoutClick = {},
        onEditProfileClick = {},
        onChangePasswordClick = {},
        onHomeClick = {},
        onFavoritesClick = {},
        onProfileClick = {}
    )
}
