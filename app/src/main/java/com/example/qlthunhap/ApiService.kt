package com.example.qlthunhap

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

// --- 1. Cấu trúc dữ liệu trả về từ API ---

data class UserResponse(val status: String, val message: String?, val data: UserData?)
data class UserData(val id: Int, val username: String, val full_name: String)

data class SimpleResponse(val status: String, val message: String?)

// Model giao dịch (Server Node.js trả về các trường này)
data class TransItem(
    val id: Int,
    val amount: Double,
    val note: String,
    val isIncome: Boolean // Node.js trả về true/false
)

// Dữ liệu gửi đi khi thêm mới
data class AddTransRequest(
    val user_id: Int,
    val amount: Double,
    val note: String,
    val isIncome: Boolean
)

// --- 2. Định nghĩa các hàm gọi API ---
interface ApiService {
    @POST("login")
    suspend fun login(@Body req: Map<String, String>): UserResponse

    @POST("register")
    suspend fun register(@Body req: Map<String, String>): SimpleResponse

    @GET("get_transactions")
    suspend fun getTransactions(@Query("user_id") userId: Int): List<TransItem>

    @POST("add_transaction")
    suspend fun addTransaction(@Body req: AddTransRequest): SimpleResponse
}

// --- 3. Cấu hình Retrofit Client ---
object RetrofitClient {
    // 10.0.2.2 là địa chỉ localhost của máy tính khi chạy trên máy ảo Android
    private const val BASE_URL = "https://appquanlichitieu.onrender.com/api/"

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}