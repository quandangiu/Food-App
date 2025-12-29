package com.example.login.Theme

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.login.ViewModel.AuthViewModel
import com.example.login.ui.theme.LoginTheme
import com.example.login.R

@Composable
fun SignUpScreen(authViewModel: AuthViewModel) {
 val userName by authViewModel.userName.collectAsState()
 val password by authViewModel.password.collectAsState()
 val fullName by authViewModel.fullName.collectAsState()
 val phoneNumber by authViewModel.phoneNumber.collectAsState()
 val address by authViewModel.address.collectAsState()
 val context: Context = LocalContext.current

 Column(
  modifier = Modifier
   .fillMaxSize()
   .padding(24.dp),
  verticalArrangement = Arrangement.Center,
  horizontalAlignment = Alignment.CenterHorizontally
 ) {
  Image(
   painter = painterResource(id = R.drawable.logo), // Thay thế bằng logo của bạn
   contentDescription = "App Logo",
   modifier = Modifier.size(100.dp)
  )
  Spacer(modifier = Modifier.height(16.dp))
  Text(
   text = "Tạo tài khoản mới",
   style = MaterialTheme.typography.headlineMedium,
   textAlign = TextAlign.Center
  )
  Spacer(modifier = Modifier.height(8.dp))
  TextField(
   value = fullName,
   onValueChange = { authViewModel.updateFullName(it) },
   label = { Text("Tên đầy đủ") },
   singleLine = true,
   modifier = Modifier.fillMaxWidth()
  )
  Spacer(modifier = Modifier.height(16.dp))
  TextField(
   value = phoneNumber,
   onValueChange = { authViewModel.updatePhoneNumber(it) },
   label = { Text("Số điện thoại") },
   singleLine = true,
   keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
   modifier = Modifier.fillMaxWidth()
  )
  Spacer(modifier = Modifier.height(16.dp))
  TextField(
   value = address,
   onValueChange = { authViewModel.updateAddress(it) },
   label = { Text("Địa chỉ") },
   singleLine = true,
   modifier = Modifier.fillMaxWidth()
  )
  Spacer(modifier = Modifier.height(16.dp))
  TextField(
   value = userName,
   onValueChange = { authViewModel.updateUserName(it) },
   label = { Text("Email") },
   singleLine = true,
   modifier = Modifier.fillMaxWidth()
  )
  Spacer(modifier = Modifier.height(16.dp))
  TextField(
   value = password,
   onValueChange = { authViewModel.updatePassword(it) },
   label = { Text("Mật khẩu") },
   visualTransformation = PasswordVisualTransformation(),
   keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
   singleLine = true,
   modifier = Modifier.fillMaxWidth()
  )
  Spacer(modifier = Modifier.height(32.dp))
  Button(
   onClick = { authViewModel.signUp() },
   modifier = Modifier
    .fillMaxWidth()
    .height(48.dp)
  ) {
   Text(text = "Đăng ký", fontSize = 16.sp)
  }
 }
}

@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
 LoginTheme {
  val fakeViewModel = AuthViewModel(LocalContext.current)
  SignUpScreen(authViewModel = fakeViewModel)
 }
}
