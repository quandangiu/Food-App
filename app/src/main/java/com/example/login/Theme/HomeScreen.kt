package com.example.foodapp.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

import com.example.login.R
import com.example.login.Screen
import com.example.login.ViewModel.ProductViewModel
import com.example.login.ui.theme.LoginTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController ,productViewModel : ProductViewModel ) {

    val productViewModel: ProductViewModel = viewModel()

    val products by productViewModel.products.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.logo), // Ensure this resource exists
                            contentDescription = "Logo",
                            modifier = Modifier
                                .size(24.dp)
                                .padding(end = 8.dp)
                        )
                        Text(text = "FoodApp", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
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
            SearchBar()
            Spacer(modifier = Modifier.height(16.dp))
            FeaturedSection()
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Danh sách món ăn",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, bottom = 16.dp)
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                items(products) { product ->
                    FoodItemCard(
                        navController = navController,

                        name = product.name,
                        description = product.mota,

                        price = "Giá: ${product.gia}k",
                        imageRes = product.imageUrl
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar() {
    TextField(
        value = "",
        onValueChange = { /* TODO: Handle text change */ },
        placeholder = { Text(text = "Tìm kiếm ...") },
        leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = "Search Icon")
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White),
        colors = TextFieldDefaults.textFieldColors(
            focusedIndicatorColor = Color.Gray

        )
    )
}

@Composable
fun FeaturedSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Nổi bật",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(3) { index ->
                FeaturedItem(
                    name = "Món ăn nổi bật $index",
                    imageRes = R.drawable.mon1 // Ensure this resource exists
                )
            }
        }
    }
}

@Composable
fun FeaturedItem(name: String, imageRes: Int) {
    Box(
        modifier = Modifier
            .size(250.dp, 180.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable { /* TODO: Handle click */ }
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(colors = listOf(Color.Transparent, Color(0x80000000))), RoundedCornerShape(16.dp))
        )
        Text(
            text = name,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        )
    }
}

@Composable
fun FoodItemCard(
    navController: NavHostController,

    name: String,
    description: String,

    price: String,
    imageRes: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate("productDetails/$name")
            }
            .clip(RoundedCornerShape(12.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = getImageResourceId(imageRes) ),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                Text(text = name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = description, fontSize = 16.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = price, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF008080))
            }
        }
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


@Composable
fun BottomNavigationBar(navController: NavHostController) {
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = navController.currentDestination?.route == Screen.Home.route,
            onClick = { navController.navigate(Screen.Home.route) }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = "Cart") },
            label = { Text("Cart") },
            selected = navController.currentDestination?.route == Screen.Cart.route,
            onClick = { navController.navigate(Screen.Cart.route) }
        )

        NavigationBarItem(
            icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            selected = navController.currentDestination?.route == Screen.Profile.route,
            onClick = { navController.navigate(Screen.Profile.route) }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    LoginTheme {
//
//        val navController = rememberNavController()
//        val productViewModel: ProductViewModel = viewModel()
//        HomeScreen(navController = navController, productViewModel = productViewModel)
    }
    }

