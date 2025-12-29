package com.example.login
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.login.ViewModel.ProductViewModel
import com.example.login.data.Cart
import com.example.login.ui.theme.LoginTheme
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun ProductScreen(
    name: String,
    productViewModel: ProductViewModel = viewModel(),
    navController: NavHostController
) {
    var currentId by remember { mutableStateOf(0) }
    LaunchedEffect(name) {
        productViewModel.getProductByName(name)
    }

    // Observe the selected product
    val selectedProduct by productViewModel.selectedProduct.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Product Details", fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF008080),
                    titleContentColor = Color.White
                )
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
                .padding(16.dp)
        ) {
            Image(
               // imgage = selectedProduct?.imageUrl,
                painter = painterResource(id = getImageResourceId(selectedProduct?.imageUrl ?: "")),
                contentDescription = "Product Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "giá : $${selectedProduct?.gia}",
                fontSize = 20.sp,
                color = Color(0xFF008080),
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "mô tả : ${selectedProduct?.mota} ",
                fontSize = 18.sp,
                color = Color(0xFF666666)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "số lượng : ${selectedProduct?.soluong} ",
                fontSize = 18.sp,
                color = Color(0xFF666666)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    selectedProduct?.let { product ->
                        val cartItem = Cart(
                            id = Random.nextInt(1, 1000000001),
                            name = product.name,
                            soluong = product.soluong, // Số lượng sản phẩm
                            gia = product.gia, // Giá sản phẩm
                            imageUrl = product.imageUrl // ID của hình ảnh sản phẩm
                        )
                        productViewModel.addToCart(cartItem)

                    } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp)),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008080))
            ) {
                Text(text = "Add to Cart", fontSize = 16.sp, color = Color.White)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Comments",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF333333)
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Placeholder for comments
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(text = "User1: Great product!", fontSize = 16.sp, color = Color(0xFF666666))
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "User2: Really liked it!", fontSize = 16.sp, color = Color(0xFF666666))
            }
        }
    }
}


@Composable
fun BottomNavigationBar(navController: NavHostController) {
    NavigationBar(
        containerColor = Color(0xFFF1F1F1),
        contentColor = Color.White
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = false,
            onClick = { navController.navigate("home") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = "Cart") },
            label = { Text("Cart") },
            selected = false,
            onClick = {navController.navigate("cart") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            selected = false,
            onClick = { navController.navigate("profile") }
        )
    }
}

@Composable
fun Avatar() {
    Image(
        painter = painterResource(id = R.drawable.logo1),
        contentDescription = "Avatar",
        modifier = Modifier.size(120.dp).clip(shape = CircleShape)
    )
}

@Composable
fun UserName() {
    Text(text = "John Doe", fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
fun ProductScreenPreview() {
    LoginTheme {
     //  ProductScreen(navController = rememberNavController())
    }
}