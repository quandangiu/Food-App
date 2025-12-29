# 🔐 Login & E-commerce App

Một ứng dụng Android hiện đại với xác thực người dùng, quản lý sản phẩm, giỏ hàng, và quản lý đơn hàng. Xây dựng bằng **Jetpack Compose** và **Firebase**.

## 📋 Mục lục
- [Tính năng](#-tính-năng)
- [Công nghệ](#-công-nghệ)
- [Yêu cầu](#-yêu-cầu)
- [Cài đặt](#-cài-đặt)
- [Cấu trúc Dự án](#-cấu-trúc-dự-án)
- [Firebase Setup](#-firebase-setup)
- [Cách Sử dụng](#-cách-sử-dụng)
- [API & Module](#-api--module)
- [Đóng góp](#-đóng-góp)
- [License](#-license)

## ✨ Tính năng

### 🔑 Xác thực & Người dùng
- ✅ Đăng nhập với email/mật khẩu
- ✅ Đăng ký tài khoản mới
- ✅ Xác thực qua Firebase Authentication
- ✅ Quản lý hồ sơ người dùng
- ✅ Phân quyền người dùng (Admin/User)

### 🛒 Quản lý Sản phẩm & Giỏ hàng
- ✅ Danh sách sản phẩm từ Firebase Realtime Database
- ✅ Tìm kiếm và lọc sản phẩm
- ✅ Quản lý giỏ hàng
- ✅ Tính toán tổng giá và khuyến mại
- ✅ Xóa và cập nhật số lượng sản phẩm

### 📦 Quản lý Đơn hàng
- ✅ Tạo đơn hàng mới
- ✅ Xem lịch sử đơn hàng
- ✅ Theo dõi trạng thái đơn hàng
- ✅ Quản lý tư cách là Admin

### 🎨 Giao diện
- ✅ Thiết kế UI hiện đại với Material Design 3
- ✅ Responsive layout
- ✅ Dark/Light theme support
- ✅ Navigation fluent với Jetpack Navigation Compose

## 🛠 Công nghệ

```
├── Kotlin              - Ngôn ngữ lập trình chính
├── Jetpack Compose     - UI framework hiện đại
├── Firebase
│   ├── Authentication  - Xác thực người dùng
│   ├── Firestore       - Cơ sở dữ liệu NoSQL
│   └── Realtime DB     - Lưu trữ dữ liệu thời gian thực
├── Jetpack Libraries
│   ├── Navigation      - Điều hướng ứng dụng
│   ├── ViewModel       - Quản lý trạng thái UI
│   ├── Lifecycle       - Quản lý vòng đời
│   └── Material 3      - Thành phần UI
└── Gradle (Kotlin DSL) - Build system
```

## 📱 Yêu cầu

- **Android Version**: Minimum SDK 24 (Android 7.0), Target SDK 34 (Android 14)
- **Java Version**: Java 8 hoặc cao hơn
- **Kotlin**: 1.9+
- **Android Studio**: Flamingo (2022.2.1) hoặc cao hơn

## 🚀 Cài đặt

### 1. Clone Repository
```bash
git clone https://github.com/yourusername/login-app.git
cd login-app
```

### 2. Mở dự án trong Android Studio
```bash
# Hoặc mở trực tiếp Android Studio và import dự án
```

### 3. Cấu hình Firebase
1. Tạo dự án trên [Firebase Console](https://console.firebase.google.com/)
2. Tải file `google-services.json`
3. Đặt file vào thư mục `app/` 
4. Bật các dịch vụ:
   - Firebase Authentication (Email/Password)
   - Cloud Firestore
   - Realtime Database

### 4. Build và Run
```bash
# Sử dụng Gradle
./gradlew build

# Chạy trên emulator hoặc thiết bị thực
./gradlew installDebug
```

## 📁 Cấu trúc Dự án

```
login/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/login/
│   │       │   ├── MainActivity.kt              # Entry point
│   │       │   ├── AppNewsScreen.kt             # Navigation root
│   │       │   ├── ViewModel/
│   │       │   │   ├── AuthViewModel.kt         # Xác thực & người dùng
│   │       │   │   ├── ProductViewModel.kt      # Quản lý sản phẩm
│   │       │   │   ├── CartViewModel.kt         # Quản lý giỏ hàng
│   │       │   │   └── OrderViewModel.kt        # Quản lý đơn hàng
│   │       │   ├── data/
│   │       │   │   ├── UserData.kt              # Model người dùng
│   │       │   │   ├── Product.kt               # Model sản phẩm
│   │       │   │   └── Order.kt                 # Model đơn hàng
│   │       │   ├── Theme/
│   │       │   │   ├── LoginScreen.kt           # Màn hình đăng nhập
│   │       │   │   ├── SignUpScreen.kt          # Màn hình đăng ký
│   │       │   │   ├── AdminScreen.kt           # Dashboard Admin
│   │       │   │   ├── ProfileScreen.kt         # Hồ sơ người dùng
│   │       │   │   └── Color.kt                 # Theme colors
│   │       │   └── ui/theme/
│   │       │       └── HomeScreen.kt            # Màn hình chính
│   │       ├── AndroidManifest.xml
│   │       └── res/
│   │           ├── drawable/
│   │           ├── layout/
│   │           ├── values/
│   │           └── colors.xml
│   ├── build.gradle.kts                         # App-level dependencies
│   └── google-services.json                     # Firebase config
├── gradle/
│   └── wrapper/
├── build.gradle.kts                             # Project-level build
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── README.md
```

## 🔥 Firebase Setup

### Authentication
```kotlin
// Đăng nhập với email/password
val auth = FirebaseAuth.getInstance()
auth.signInWithEmailAndPassword(email, password)
    .addOnCompleteListener { task ->
        if (task.isSuccessful) {
            val user = auth.currentUser
            // Đăng nhập thành công
        }
    }
```

### Firestore - Lưu dữ liệu người dùng
```kotlin
val db = FirebaseFirestore.getInstance()
val userRef = db.collection("users").document(userId)
userRef.set(userMap).addOnSuccessListener { /* ... */ }
```

### Realtime Database - Sản phẩm & Đơn hàng
```kotlin
val database = FirebaseDatabase.getInstance()
val ref = database.reference.child("products")
ref.addValueEventListener(object : ValueEventListener {
    override fun onDataChange(snapshot: DataSnapshot) {
        // Xử lý dữ liệu
    }
    override fun onCancelled(error: DatabaseError) {}
})
```

## 💻 Cách Sử dụng

### Dòng chảy của ứng dụng

```
┌─────────────────┐
│   MainActivity   │
└────────┬────────┘
         │
    ┌────v─────────────────┐
    │  AppNewsScreen (Nav)  │
    └────┬──────────────────┘
         │
         ├─→ LoginScreen      (Đăng nhập)
         │   └─→ AuthViewModel (xử lý logic)
         │
         ├─→ SignUpScreen     (Đăng ký)
         │
         ├─→ HomeScreen       (Danh sách sản phẩm)
         │   └─→ ProductViewModel
         │
         ├─→ CartScreen       (Giỏ hàng)
         │   └─→ CartViewModel
         │
         ├─→ OrderScreen      (Đơn hàng)
         │   └─→ OrderViewModel
         │
         ├─→ ProfileScreen    (Hồ sơ)
         │
         └─→ AdminScreen      (Quản lý)
```

### Ví dụ: Đăng nhập
```kotlin
// Trong LoginScreen
Button(
    onClick = {
        authViewModel.login(email, password)
    }
) {
    Text("Đăng Nhập")
}

// AuthViewModel xử lý:
fun login(email: String, password: String) {
    viewModelScope.launch {
        try {
            auth.signInWithEmailAndPassword(email, password).await()
            _loginState.value = true
        } catch (e: Exception) {
            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
        }
    }
}
```

## 📚 API & Module

### AuthViewModel
| Phương thức | Mô tả |
|-----------|------|
| `login()` | Đăng nhập với email/password |
| `signUp()` | Tạo tài khoản mới |
| `logout()` | Đăng xuất |
| `getCurrentUser()` | Lấy thông tin người dùng hiện tại |
| `updateUserProfile()` | Cập nhật hồ sơ |

### ProductViewModel
| Phương thức | Mô tả |
|-----------|------|
| `getProducts()` | Lấy danh sách sản phẩm |
| `searchProducts()` | Tìm kiếm sản phẩm |
| `getProductDetail()` | Chi tiết sản phẩm |

### CartViewModel
| Phương thức | Mô tả |
|-----------|------|
| `addToCart()` | Thêm vào giỏ hàng |
| `removeFromCart()` | Xóa khỏi giỏ |
| `updateQuantity()` | Cập nhật số lượng |
| `getCartTotal()` | Tính tổng giá |

### OrderViewModel
| Phương thức | Mô tả |
|-----------|------|
| `createOrder()` | Tạo đơn hàng mới |
| `getOrders()` | Lấy lịch sử đơn hàng |
| `updateOrderStatus()` | Cập nhật trạng thái |

## 🎯 Các Màn hình Chính

### 1. **Login Screen** 🔑
- Đăng nhập email/password
- Link đến màn hình đăng ký
- Reset password option

### 2. **Sign Up Screen** 📝
- Tạo tài khoản mới
- Chọn vai trò (Admin/User)
- Validate email format

### 3. **Home Screen** 🏠
- Danh sách sản phẩm
- Tìm kiếm & lọc
- Thêm vào giỏ hàng

### 4. **Cart Screen** 🛒
- Xem items trong giỏ
- Cập nhật số lượng
- Tính tổng & thuế
- Checkout

### 5. **Order Screen** 📦
- Lịch sử đơn hàng
- Xem chi tiết đơn
- Theo dõi trạng thái

### 6. **Admin Screen** ⚙️
- Quản lý sản phẩm
- Xem tất cả đơn hàng
- Quản lý người dùng

## 🔐 Bảo mật

- ✅ Xác thực Firebase đủ mạnh
- ✅ Rules Firestore bảo vệ dữ liệu
- ✅ ProGuard minification cho release build
- ✅ Lưu token an toàn

## 📊 Dependencies

```gradle
// Jetpack Compose
androidx.compose:compose-bom:2023.08.00
androidx.compose.ui:ui
androidx.compose.material3:material3

// Firebase
firebase-auth-ktx:23.0.0
firebase-firestore-ktx:25.0.0
firebase-database:21.0.0

// Navigation
androidx.navigation:navigation-compose:2.7.7

// Lifecycle
androidx.lifecycle:lifecycle-runtime-ktx:2.7.0
androidx.lifecycle:lifecycle-viewmodel-android:2.8.0
```

## 🤝 Đóng góp

Chúng tôi rất chào đón những đóng góp của bạn!

1. Fork repository
2. Tạo branch feature (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Mở Pull Request

## 📄 License

Dự án này được cấp phép dưới [MIT License](LICENSE) - xem file [LICENSE](LICENSE) để chi tiết.

## 👨‍💻 Tác giả

**Quan** - [GitHub](https://github.com/yourusername)

## 📧 Liên hệ

- Email: your.email@example.com
- GitHub Issues: [Tạo issue mới](https://github.com/yourusername/login-app/issues)

## 🙏 Cảm ơn

- [Firebase](https://firebase.google.com/) - Backend services
- [Google Android](https://developer.android.com/) - Android documentation
- [Jetpack Compose](https://developer.android.com/jetpack/compose) - Modern UI toolkit

---

**⭐ Nếu bạn thấy hữu ích, hãy star repository này!**

#   F o o d - A p p  
 