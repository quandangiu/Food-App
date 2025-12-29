import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.login.R
import com.example.login.ViewModel.AuthViewModel
import com.example.login.ViewModel.ProductViewModel
import com.example.login.data.Cart
import com.example.login.data.Order
import com.example.login.data.Product
import com.example.login.ui.theme.LoginTheme
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import com.google.firebase.database.ValueEventListener

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel()

) {
 //authViewModel: AuthViewModel = viewModel() // Add your AuthViewModel
    val productViewModel: ProductViewModel = viewModel() // Inject ProductViewModel
    val cartItems by productViewModel.cartItems.collectAsState() // Observe cart items from ViewModel
    var totalAmount by remember { mutableStateOf(0.0) }
    var showDialog by remember { mutableStateOf(false) } // State to manage dialog visibility
    val userProfile by authViewModel.userProfile.collectAsState()
    val userName by authViewModel.userName.collectAsState()

    LaunchedEffect(userName) {
        authViewModel.signIn()
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cart") }
            )
        },
        bottomBar = {
            BottomNavigationBar(navController)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF0F0F0))
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Your Cart",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, bottom = 16.dp)
            )
            if (cartItems.isEmpty()) {
                Text(
                    text = "Your cart is empty",
                    fontSize = 16.sp,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    items(cartItems) { cartItem ->
                        CartItemCard(
                            cartItem = cartItem,
                            maxQuantity = cartItem.soluong, // Set your max quantity here
                            onRemove = { productViewModel.removeFromCart(cartItem.id) },
                            onQuantityChange = { newQuantity ->
                                productViewModel.updateCartItemQuantity(cartItem, newQuantity)
                            }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        totalAmount = calculateTotalAmount(cartItems)
                        showDialog = true // Show the dialog on button click
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(text = "Checkout")
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Total Amount: $totalAmount",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    if (showDialog) {
        userProfile?.userName?.let { userName ->
            CheckoutDialog(
                cartItems = cartItems,
                totalAmount = totalAmount,
                userName = userName,
                onConfirm = {
                    showDialog = false
                    addOrderToDatabase(userName, cartItems, totalAmount)
                },
                onDismiss = { showDialog = false }
            )
        }
    }
}

@Composable
fun CartItemCard(
    cartItem: Cart,
    maxQuantity: Int,
    onRemove: () -> Unit,
    onQuantityChange: (Int) -> Unit
) {
    var quantity by remember { mutableStateOf(cartItem.soluong) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(id = getImageResourceId(cartItem.imageUrl)),
                    contentDescription = cartItem.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Text(text = cartItem.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))

                Text(text = "Price: ${cartItem.gia}", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF008080))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Quantity: ", fontSize = 16.sp)
                    IconButton(onClick = {
                        if (quantity > 1) {
                            quantity -= 1
                            onQuantityChange(quantity)
                        }
                    }) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease Quantity")
                    }
                    Text(text = quantity.toString(), fontSize = 16.sp)
                    IconButton(onClick = {
                        if (quantity < maxQuantity) {
                            quantity += 1
                            onQuantityChange(quantity)
                        }
                    }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Increase Quantity")
                    }
                }
            }
            IconButton(onClick = onRemove) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove")
            }
        }
    }
}

@Composable
fun CheckoutDialog(
    cartItems: List<Cart>,
    totalAmount: Double,
    userName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Confirm Purchase")
        },
        text = {
            Column {
                Text(text = "bạn thật sự muốn mua sản phẩm này chứ ?")
                Spacer(modifier = Modifier.height(8.dp))
                cartItems.forEach { item ->
                    Text(text = "${item.name} - Quantity: ${item.soluong} - Price: ${item.gia}")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Total Amount: $$totalAmount", fontWeight = FontWeight.Bold)
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Confirm")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
//fun addOrderToDatabase(userName: String, cartItems: List<Cart>, totalAmount: Double) {
//    val database = FirebaseDatabase.getInstance()
//    val ordersRef = database.getReference("orders")
//
//    val productName = cartItems.first().name // Giả sử lấy tên sản phẩm đầu tiên trong danh sách
//
//    // Truy vấn để lấy ID của sản phẩm dựa trên tên
//    val productsRef = database.getReference("products")
//    productsRef.orderByChild("name").equalTo(productName).addListenerForSingleValueEvent(object :
//        ValueEventListener {
//        override fun onDataChange(dataSnapshot: DataSnapshot) {
//            for (productSnapshot in dataSnapshot.children) {
//                val productId = productSnapshot.key ?: ""
//
//                // Giảm số lượng sản phẩm trong kho và thêm đơn hàng vào cơ sở dữ liệu
//                decreaseProductQuantityInStock(productId, cartItems.first().soluong)
//
//                // Thêm đơn hàng vào cơ sở dữ liệu
//                val order = Order(
//                    userName = userName,
//                    items = cartItems,
//                    totalAmount = totalAmount
//                )
//                ordersRef.push().setValue(order)
//            }
//
//        }
//
//        override fun onCancelled(databaseError: DatabaseError) {
//            // Xử lý khi truy vấn bị hủy
//        }
//    })
//}
fun addOrderToDatabase(userName: String, cartItems: List<Cart>, totalAmount: Double) {
    val database = FirebaseDatabase.getInstance()
    val ordersRef = database.getReference("orders")

    // Iterate over each cart item to update the stock
    for (cartItem in cartItems) {
        val productName = cartItem.name

        // Query to get the ID of the product based on the name
        val productsRef = database.getReference("products")
        productsRef.orderByChild("name").equalTo(productName).addListenerForSingleValueEvent(object :
            ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                for (productSnapshot in dataSnapshot.children) {
                    val productId = productSnapshot.key ?: ""

                    // Decrease the quantity of the product in stock
                    decreaseProductQuantityInStock(productId, cartItem.soluong)
                }
            }

            override fun onCancelled(databaseError: DatabaseError) {
                // Handle when the query is canceled
            }
        })
    }

    // Add the order to the database after updating all product quantities
    val order = Order(
        userName = userName,
        items = cartItems,
        totalAmount = totalAmount
    )
    ordersRef.push().setValue(order)
}

fun decreaseProductQuantityInStock(productId: String, quantity: Int) {
    val database = FirebaseDatabase.getInstance()
    val productsRef = database.getReference("products").child(productId)

    productsRef.runTransaction(object : Transaction.Handler {
        override fun doTransaction(mutableData: MutableData): Transaction.Result {
            val product = mutableData.getValue(Product::class.java)
                ?: return Transaction.success(mutableData) // Sản phẩm không tồn tại, không thực hiện gì cả

            // Giảm số lượng sản phẩm trong kho
            val newQuantity = product.soluong - quantity
            if (newQuantity >= 0) {
                product.soluong = newQuantity
                mutableData.value = product
                return Transaction.success(mutableData)
            } else {
                return Transaction.abort() // Số lượng sản phẩm không đủ trong kho, hủy giao dịch
            }
        }

        override fun onComplete(
            databaseError: DatabaseError?,
            committed: Boolean,
            dataSnapshot: DataSnapshot?
        ) {
            if (committed) {
                // Giao dịch thành công, cập nhật dữ liệu trong cơ sở dữ liệu
            } else {
                // Giao dịch không thành công, xử lý khi số lượng sản phẩm không đủ trong kho
            }
        }
    })
}


@Composable
fun BottomNavigationBar(navController: NavHostController) {
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = navController.currentDestination?.route == "home",
            onClick = { navController.navigate("home") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = "Cart") },
            label = { Text("Cart") },
            selected = navController.currentDestination?.route == "cart",
            onClick = { navController.navigate("cart") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            selected = navController.currentDestination?.route == "profile",
            onClick = { navController.navigate("profile") }
        )
    }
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

fun calculateTotalAmount(cartItems: List<Cart>): Double {
    var total = 0.0
    for (cartItem in cartItems) {
        total += cartItem.gia * cartItem.soluong
    }
    return total
}

@Preview(showBackground = true)
@Composable
fun CartScreenPreview() {
    LoginTheme {
        val navController = rememberNavController()
        CartScreen(navController = navController)
    }
}
