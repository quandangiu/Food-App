package com.example.login.Theme

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

import com.example.login.R
import com.example.login.Screen
import com.example.login.ViewModel.AuthViewModel
import com.example.login.ViewModel.ProductViewModel
import com.example.login.data.Order
import com.example.login.data.Product
import com.example.login.data.UserData
import com.example.login.ui.theme.LoginTheme
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen( navController: NavHostController,
    authViewModel : AuthViewModel = viewModel()) {
    val context: Context = LocalContext.current

    var productName by remember { mutableStateOf("") }
    var mota by remember { mutableStateOf("") }
    var soluong by remember { mutableStateOf("") }
    var gia by remember { mutableStateOf("") }
    var anh by remember { mutableStateOf("") }
    val productViewModel: ProductViewModel = viewModel()

    val productList by productViewModel.products.collectAsState()
    val userList by authViewModel.userList.collectAsState()
    val orderList by authViewModel.orderList.collectAsState()
    // State variables for edit dialog
    var showEditDialog by remember { mutableStateOf(false) }
    var currentProduct by remember { mutableStateOf<Product?>(null) }
    var currentProductId by remember { mutableStateOf(0) }
    var currentId by remember { mutableStateOf(0) }
    var showUserListDialog by remember { mutableStateOf(false) }
    var showOrderListDialog by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F2F2))
            .padding(16.dp)
    ) {
        Text(
            text = "Admin Panel",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Product Management",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold
            ),
            textAlign = TextAlign.Start
        )
        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = productName,
            onValueChange = { productName = it },
            label = { Text("Product Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = mota,
            onValueChange = { mota = it },
            label = { Text("Product Description") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = soluong,
            onValueChange = { soluong = it },
            label = { Text("Số lượng") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = gia,
            onValueChange = { gia = it },
            label = { Text("Product Price") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = anh,
            onValueChange = { anh = it },
            label = { Text("nhap anh") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {
                    val product = Product(
                        id = currentId, // Firebase will generate the ID
                        name = productName,
                        soluong = soluong.toIntOrNull() ?: 0,
                        gia = gia.toDoubleOrNull() ?: 0.0,
                        mota = mota,
                        imageUrl = anh
                    )
                    productViewModel.addProduct(product)
                    // Clear input fields after adding
                    currentId++
                    productName = ""
                    mota = ""
                    soluong = ""
                    gia = ""
                    anh = ""
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Add Product")
            }

            Button(
                onClick = {
                    // Hiển thị danh sách người dùng khi nút được nhấn
                    showUserListDialog = true
                    // Gọi hàm để lấy danh sách người dùng từ Realtime Firebase
                    authViewModel.getUsersFromFirebase()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Xem Người Dùng")
            }
            Button(
                onClick = {
                    // Show order list dialog when the button is clicked
                    //  showOrderListDialog = true
                    // Call the function to get order list from Firebase
                    // authViewModel.getOrdersFromFirebase()
                    // authViewModel.logout()
                    navController.navigate(Screen.Home.route)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "đến trang chủ ")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(productList) { product ->
                ProductItem(product,
                    onEdit = {

                        currentProduct = product
                        currentProductId = product.id
                        showEditDialog = true
                    },
                    onDelete = { productViewModel.removeFromProduct(product.id) }
                )
            }
        }
    }
    if (showOrderListDialog) {
        OrderListDialog(
            orderList = orderList,
            onDismiss = { showOrderListDialog = false }
        )
    }
    if (showUserListDialog) {
        UserListDialog(
            userList = userList,
            onDismiss = { showUserListDialog = false }
        )
    }
    if (showEditDialog && currentProduct != null) {
        EditProductDialog(
            product = currentProduct!!,
            productId = currentProductId,
            onDismiss = { showEditDialog = false },
            onSave = { updatedProduct, productId ->
                productViewModel.updateProduct(updatedProduct, productId)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun ProductItem(product: Product, onEdit: (Int) -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Image(
                    painter = painterResource(id = getImageResourceId(product.imageUrl)),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Text(text = product.name, fontWeight = FontWeight.Bold)
                Text(text = "Price: ${product.gia}")
                Text(text = "Quantity: ${product.soluong}")
            }
            Row {
                IconButton(onClick ={ onEdit(product.id) }) {
                    Icon(
                       imageVector = Icons.Default.Edit,
                        contentDescription = "Edit"
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Edit"
                    )
                }
            }
        }
    }
}
@Composable
fun UserListDialog(
    userList: List<UserData>,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(300.dp)
                .height(400.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.Top
            ) {
                Text(
                    text = "Danh sách Người Dùng",
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LazyColumn {
                    items(userList) { user ->
                        Text(text ="tên: ${user.fullName}", modifier = Modifier.padding(bottom = 4.dp))
                        Text(text ="sdt: ${user.phoneNumber}", modifier = Modifier.padding(bottom = 4.dp))
                        Text(text = "email: ${user.email}", modifier = Modifier.padding(bottom = 4.dp))
                        Text(text = "role: ${user.role}", modifier = Modifier.padding(bottom = 4.dp))
                        Text(text = "dia chi: ${user.address}", modifier = Modifier.padding(bottom = 4.dp))
                        Text(text ="---------------------------------------------------", modifier = Modifier.padding(bottom = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun OrderListDialog(
    orderList: List<Order>,
    onDismiss: () -> Unit
) {
    //val authViewModel : AuthViewModel = viewModel()
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(300.dp)
                .height(400.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.Top
            ) {
                Text(
                    text = "Danh sách Hoá Đơn",
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LazyColumn {
                    items(orderList) { order ->
                        Text(
                            text = "Tên Người Dùng: ${order.userName}",
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Button(
                            onClick = {
                                // Call the function to delete order by username
                               // deleteOrderByUserName(order.userName)
                            },
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Text(text = "Xóa Hoá Đơn")
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun EditProductDialog(product: Product, productId: Int, onDismiss: () -> Unit, onSave: (Product, Int) -> Unit) {
    var productName by remember { mutableStateOf(product.name) }
    var productDescription by remember { mutableStateOf(product.mota) }
    var productQuantity by remember { mutableStateOf(product.soluong.toString()) }
    var productPrice by remember { mutableStateOf(product.gia.toString()) }
    var productImage by remember { mutableStateOf(product.imageUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Product") },
        text = {
            Column {
                TextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = { Text("Product Name") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = productDescription,
                    onValueChange = { productDescription = it },
                    label = { Text("Product Description") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = productQuantity,
                    onValueChange = { productQuantity = it },
                    label = { Text("Quantity") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = productPrice,
                    onValueChange = { productPrice = it },
                    label = { Text("Product Price") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = productImage,
                    onValueChange = { productImage = it },
                    label = { Text("Product Image URL") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updatedProduct = product.copy(
                        name = productName,
                        mota = productDescription,
                        soluong = productQuantity.toIntOrNull() ?: 0,
                        gia = productPrice.toDoubleOrNull() ?: 0.0,
                        imageUrl = productImage
                    )
                    onSave(updatedProduct,productId)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
fun getImageResourceId(imageName: String): Int {
    return when (imageName) {
        "mon1" -> R.drawable.mon1
        "mon2" -> R.drawable.mon2
        "mon3" -> R.drawable.mon3
        "mon4" -> R.drawable.mon4
        "mon5" -> R.drawable.mon5
        "mon6" -> R.drawable.mon6
        "mon7" -> R.drawable.mon7
        "mon8" -> R.drawable.mon8


        else -> R.drawable.mon3 // Return a default image if not found
    }
}
@Preview(showBackground = true)
@Composable
fun AdminScreenPreview() {

    LoginTheme {
      //  AdminScreen(authViewModel = authViewModel)
    }
}


