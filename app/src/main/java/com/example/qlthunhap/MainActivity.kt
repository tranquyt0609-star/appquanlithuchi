package com.example.qlthunhap

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

// Biến toàn cục lưu ID người dùng sau khi đăng nhập
private var currentUserId: Int = -1

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = "login") {
                composable("login") { LoginScreen(navController) }
                composable("register") { RegisterScreen(navController) }
                composable("home") { HomeScreen(navController) }
                composable("add") { AddScreen(navController) }
                composable("stats") { StatsScreen(navController) }
                composable("chart") { ChartScreen(navController) }
            }
        }
    }
}

// ======================= MÀN 1: ĐĂNG NHẬP (GỌI API) =======================
@Composable
fun LoginScreen(nav: NavController) {
    var u by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }

    // Biến trạng thái để ẩn/hiện mật khẩu
    var passwordVisible by remember { mutableStateOf(false) }

    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("QUẢN LÝ CHI TIÊU", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.Blue)
        Spacer(Modifier.height(40.dp))

        OutlinedTextField(value = u, onValueChange = { u = it }, label = { Text("Tài khoản") }, modifier = Modifier.fillMaxWidth())

        Spacer(Modifier.height(12.dp))

        // --- SỬA ĐOẠN MẬT KHẨU TẠI ĐÂY ---
        OutlinedTextField(
            value = p,
            onValueChange = { p = it },
            label = { Text("Mật khẩu") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            // Cài đặt loại bàn phím là Password
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            // Logic ẩn/hiện: Nếu visible=true thì hiện chữ, ngược lại thì hiện dấu chấm
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            // Nút con mắt
            trailingIcon = {
                val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                val description = if (passwordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu"

                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = description)
                }
            }
        )
        // ------------------------------------

        Spacer(Modifier.height(24.dp))

        Button(onClick = {
            if(u.isBlank() || p.isBlank()) return@Button
            scope.launch {
                try {
                    val res = RetrofitClient.instance.login(mapOf("username" to u, "password" to p))
                    if (res.status == "success" && res.data != null) {
                        currentUserId = res.data.id
                        Toast.makeText(ctx, "Xin chào ${res.data.full_name}", Toast.LENGTH_SHORT).show()
                        nav.navigate("home") { popUpTo("login") { inclusive = true } }
                    } else {
                        Toast.makeText(ctx, res.message ?: "Đăng nhập thất bại", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(ctx, "Lỗi kết nối: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("ĐĂNG NHẬP") }

        TextButton(onClick = { nav.navigate("register") }) { Text("Chưa có tài khoản? Đăng ký") }
    }
}
// ======================= MÀN 2: ĐĂNG KÝ (GỌI API) =======================
@Composable
fun RegisterScreen(nav: NavController) {
    var u by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }

    // Biến trạng thái ẩn/hiện mật khẩu cho màn đăng ký
    var passwordVisible by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center) {
        Text("ĐĂNG KÝ", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(value = u, onValueChange = { u = it }, label = { Text("Tên đăng nhập") }, modifier = Modifier.fillMaxWidth())

        Spacer(Modifier.height(12.dp))

        // --- SỬA ĐOẠN MẬT KHẨU TẠI ĐÂY ---
        OutlinedTextField(
            value = p,
            onValueChange = { p = it },
            label = { Text("Mật khẩu") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = null)
                }
            }
        )
        // ------------------------------------

        Spacer(Modifier.height(24.dp))

        Button(onClick = {
            if(u.isNotBlank() && p.isNotBlank()) {
                scope.launch {
                    try {
                        val res = RetrofitClient.instance.register(mapOf("username" to u, "password" to p))
                        if(res.status == "success") {
                            Toast.makeText(ctx, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                            nav.popBackStack()
                        } else {
                            Toast.makeText(ctx, res.message, Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(ctx, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("ĐĂNG KÝ NGAY") }
        TextButton(onClick = { nav.popBackStack() }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Quay lại") }
    }
}
// ======================= MÀN 3: TRANG CHỦ (HOME) =======================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: NavController) {
    var balance by remember { mutableLongStateOf(0) }
    var list by remember { mutableStateOf(listOf<TransItem>()) }
    val scope = rememberCoroutineScope()

    fun loadData() {
        scope.launch {
            try {
                // Lấy danh sách từ API
                val items = RetrofitClient.instance.getTransactions(currentUserId)
                list = items

                // Tính toán số dư
                var income = 0.0
                var expense = 0.0
                items.forEach {
                    if(it.isIncome) income += it.amount else expense += it.amount
                }
                balance = (income - expense).toLong()
            } catch (e: Exception) {
                // Ignore error or show toast
            }
        }
    }

    LaunchedEffect(Unit) { loadData() }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { nav.navigate("add") }) { Icon(Icons.Default.Add, contentDescription = "Add") }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth().height(120.dp)) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Số dư hiện tại", fontSize = 16.sp)
                    Text("${String.format("%,d", balance)} đ", fontSize = 32.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Button(onClick = { nav.navigate("stats") }, modifier = Modifier.weight(1f)) { Text("Số liệu") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { nav.navigate("chart") }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B)), modifier = Modifier.weight(1f)) { Text("Biểu đồ") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = { nav.navigate("login") }, colors = ButtonDefaults.buttonColors(containerColor = Color.Gray), modifier = Modifier.weight(1f)) { Text("Thoát") }
            }
            Spacer(Modifier.height(16.dp))
            Text("Lịch sử giao dịch (Server):", fontWeight = FontWeight.Bold)
            Divider(Modifier.padding(vertical = 8.dp))
            LazyColumn {
                items(list) { item -> TransactionItem(item) }
            }
        }
    }
}

@Composable
fun TransactionItem(item: TransItem) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(item.note, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(if (item.isIncome) "Khoản thu" else "Khoản chi", fontSize = 12.sp, color = Color.Gray)
        }
        Text(
            (if(item.isIncome) "+ " else "- ") + String.format("%,.0f", item.amount),
            color = if (item.isIncome) Color(0xFF2E7D32) else Color.Red,
            fontWeight = FontWeight.Bold, fontSize = 16.sp
        )
    }
    Divider(color = Color.LightGray, thickness = 0.5.dp)
}

// ======================= MÀN 4: THÊM GIAO DỊCH =======================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(nav: NavController) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("Thêm Giao Dịch") }) }) { p ->
        Column(Modifier.padding(p).padding(16.dp)) {
            OutlinedTextField(value = amount, onValueChange = { if(it.all { c -> c.isDigit() }) amount = it }, label = { Text("Số tiền") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Ghi chú") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth()) {
                FilterChip(selected = !isIncome, onClick = { isIncome = false }, label = { Text("💸 Chi Tiêu") }, modifier = Modifier.weight(1f).padding(end = 8.dp))
                FilterChip(selected = isIncome, onClick = { isIncome = true }, label = { Text("💰 Thu Nhập") }, modifier = Modifier.weight(1f).padding(start = 8.dp))
            }
            Spacer(Modifier.height(32.dp))
            Button(onClick = {
                val finalAmount = amount.toDoubleOrNull()
                if (finalAmount != null && note.isNotBlank()) {
                    scope.launch {
                        try {
                            // Gửi dữ liệu lên API
                            val req = AddTransRequest(currentUserId, finalAmount, note, isIncome)
                            val res = RetrofitClient.instance.addTransaction(req)
                            if(res.status == "success") {
                                Toast.makeText(ctx, "Đã lưu lên Server!", Toast.LENGTH_SHORT).show()
                                nav.navigate("home") { popUpTo("home") { inclusive = true } }
                            } else {
                                Toast.makeText(ctx, "Lỗi: ${res.message}", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(ctx, "Lỗi mạng: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("LƯU LÊN SERVER") }
            TextButton(onClick = { nav.popBackStack() }, modifier = Modifier.fillMaxWidth()) { Text("Hủy bỏ") }
        }
    }
}

// ======================= MÀN 5 & 6 (STATS & CHART) =======================
// Các màn hình này logic tương tự Home, gọi API lấy List về rồi tính toán
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(nav: NavController) {
    var totalIncome by remember { mutableDoubleStateOf(0.0) }
    var totalExpense by remember { mutableDoubleStateOf(0.0) }

    LaunchedEffect(Unit) {
        try {
            val list = RetrofitClient.instance.getTransactions(currentUserId)
            totalIncome = list.filter { it.isIncome }.sumOf { it.amount }
            totalExpense = list.filter { !it.isIncome }.sumOf { it.amount }
        } catch (_: Exception) {}
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Báo Cáo") }, navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                Column(Modifier.padding(24.dp)) {
                    Text("Tổng Thu", color = Color(0xFF2E7D32))
                    Text("+ ${String.format("%,.0f", totalIncome)} đ", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(24.dp)) {
                    Text("Tổng Chi", color = Color(0xFFC62828))
                    Text("- ${String.format("%,.0f", totalExpense)} đ", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartScreen(nav: NavController) {
    var totalIncome by remember { mutableDoubleStateOf(0.0) }
    var totalExpense by remember { mutableDoubleStateOf(0.0) }

    LaunchedEffect(Unit) {
        try {
            val list = RetrofitClient.instance.getTransactions(currentUserId)
            totalIncome = list.filter { it.isIncome }.sumOf { it.amount }
            totalExpense = list.filter { !it.isIncome }.sumOf { it.amount }
        } catch (_: Exception) {}
    }

    val total = totalIncome + totalExpense
    val incomeAngle = if (total > 0) (totalIncome / total * 360f).toFloat() else 0f
    val expenseAngle = if (total > 0) (totalExpense / total * 360f).toFloat() else 0f

    Scaffold(topBar = { TopAppBar(title = { Text("Biểu Đồ") }, navigationIcon = { IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(20.dp))
            if (total == 0.0) {
                Text("Chưa có dữ liệu", color = Color.Gray)
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(220.dp)) {
                        drawArc(color = Color(0xFF4CAF50), startAngle = -90f, sweepAngle = incomeAngle, useCenter = true)
                        drawArc(color = Color(0xFFF44336), startAngle = -90f + incomeAngle, sweepAngle = expenseAngle, useCenter = true)
                    }
                }
                Spacer(Modifier.height(40.dp))
                // Chú thích
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Thu Nhập: ${String.format("%.1f", (totalIncome/total)*100)}%", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                    Text("Chi Tiêu: ${String.format("%.1f", (totalExpense/total)*100)}%", color = Color(0xFFF44336), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}