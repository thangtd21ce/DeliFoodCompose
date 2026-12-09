package com.example.delifoodcompose.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.delifoodcompose.model.CartItem
import com.example.delifoodcompose.model.CategoryItem
import com.example.delifoodcompose.model.FoodItem
import com.example.delifoodcompose.model.FoodResponse
import com.example.delifoodcompose.model.OrderDetailItem
import com.example.delifoodcompose.model.User
import com.example.delifoodcompose.network.RetrofitClient
import com.google.gson.Gson
import kotlinx.coroutines.launch

class FoodViewModel : ViewModel() {
    var foodList by mutableStateOf<List<FoodItem>>(emptyList())
        private set

    var categoryList by mutableStateOf<List<CategoryItem>>(emptyList())
        private set

    var selectedCategoryId by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var cartItems by mutableStateOf<List<CartItem>>(emptyList())
        private set

    var currentUser by mutableStateOf<User?>(null)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var orderSuccessMessage by mutableStateOf<String?>(null)
        private set

    val filteredFoodList: List<FoodItem>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return foodList
            return foodList.filter { item ->
                item.tensp.contains(q, ignoreCase = true) ||
                        item.mota.contains(q, ignoreCase = true)
            }
        }

    init {
        fetchCategories()
        fetchNewFoods()
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun clearOrderSuccessMessage() {
        orderSuccessMessage = null
    }

    fun fetchCategories() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getCategories()
                if (response.success && response.result != null) {
                    categoryList = response.result
                }
            } catch (_: Exception) {
                // Giữ nguyên giao diện nếu chưa tải được danh mục
            }
        }
    }

    fun fetchNewFoods() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            selectedCategoryId = null
            searchQuery = ""
            try {
                val response = RetrofitClient.api.getNewFoods()
                if (response.success && response.result != null) {
                    foodList = response.result
                } else {
                    errorMessage = response.message
                }
            } catch (e: Exception) {
                errorMessage = "Lỗi kết nối: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    fun selectCategory(categoryId: String?) {
        if (categoryId == null) {
            fetchNewFoods()
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            selectedCategoryId = categoryId
            searchQuery = ""
            try {
                val rawJson = RetrofitClient.api.getFoodsByCategory(categoryId).trim()
                val gson = Gson()
                val parsedList: List<FoodItem> = if (rawJson.startsWith("[")) {
                    gson.fromJson(rawJson, Array<FoodItem>::class.java)?.toList() ?: emptyList()
                } else {
                    val objResponse = gson.fromJson(rawJson, FoodResponse::class.java)
                    objResponse?.result ?: emptyList()
                }
                foodList = parsedList
                if (foodList.isEmpty()) {
                    errorMessage = "Không có món ăn nào thuộc loại này"
                }
            } catch (e: Exception) {
                errorMessage = "Lỗi tải món theo loại: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    fun login(
        email: String,
        pass: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.login(email, pass)
                if (response.success) {
                    currentUser = response.result?.firstOrNull()
                    onSuccess()
                } else {
                    onError(response.message)
                }
            } catch (e: Exception) {
                onError("Lỗi kết nối: ${e.localizedMessage}")
            }
        }
    }

    fun register(
        email: String,
        pass: String,
        username: String,
        mobile: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.register(email, pass, username, mobile)
                if (response.success) {
                    onSuccess(response.message)
                } else {
                    onError(response.message)
                }
            } catch (e: Exception) {
                onError("Lỗi kết nối: ${e.localizedMessage}")
            }
        }
    }

    fun logout() {
        currentUser = null
        cartItems = emptyList()
    }

    fun addToCart(food: FoodItem, quantity: Int = 1) {
        val currentList = cartItems.toMutableList()
        val index = currentList.indexOfFirst { it.food.id == food.id }
        if (index != -1) {
            val existing = currentList[index]
            currentList[index] = existing.copy(quantity = existing.quantity + quantity)
        } else {
            currentList.add(CartItem(food, quantity))
        }
        cartItems = currentList
    }

    fun updateCartQuantity(foodId: String, newQty: Int) {
        val currentList = cartItems.toMutableList()
        val index = currentList.indexOfFirst { it.food.id == foodId }
        if (index != -1) {
            if (newQty <= 0) {
                currentList.removeAt(index)
            } else {
                currentList[index] = currentList[index].copy(quantity = newQty)
            }
            cartItems = currentList
        }
    }

    fun removeFromCart(food: FoodItem) {
        cartItems = cartItems.filterNot { it.food.id == food.id }
    }

    fun changeCartQuantity(food: FoodItem, delta: Int) {
        val currentList = cartItems.toMutableList()
        val index = currentList.indexOfFirst { it.food.id == food.id }
        if (index != -1) {
            val current = currentList[index]
            val newQty = current.quantity + delta
            if (newQty <= 0) {
                currentList.removeAt(index)
            } else {
                currentList[index] = current.copy(quantity = newQty)
            }
            cartItems = currentList
        }
    }

    fun getTotalPrice(): Long {
        return cartItems.sumOf { item ->
            val unitPrice = item.food.giasp.filter { it.isDigit() }.toLongOrNull() ?: 0L
            unitPrice * item.quantity
        }
    }

    fun getTotalCartCount(): Int {
        return cartItems.sumOf { it.quantity }
    }

    fun getFoodById(id: String): FoodItem? {
        return foodList.find { it.id == id }
    }

    fun placeOrder(
        diachi: String,
        sdt: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val user = currentUser
                val idUser = user?.id?.ifBlank { "1" } ?: "1"
                val email = user?.email?.ifBlank { "khachhang@gmail.com" } ?: "khachhang@gmail.com"
                val tongTien = getTotalPrice().toString()
                val tongSoLuong = getTotalCartCount()

                val detailList = cartItems.map {
                    OrderDetailItem(
                        idsp = it.food.id,
                        tensp = it.food.tensp.replace("\"", "'"),
                        giasp = it.food.giasp,
                        soluong = it.quantity
                    )
                }
                val chiTietJson = Gson().toJson(detailList)

                val rawResponse = RetrofitClient.api.createOrder(
                    sdt = sdt,
                    email = email,
                    tongtien = tongTien,
                    iduser = idUser,
                    diachi = diachi,
                    soluong = tongSoLuong,
                    chitiet = chiTietJson
                ).trim()

                val hasPhpError = rawResponse.contains("Fatal error", ignoreCase = true) ||
                        rawResponse.contains("mysqli_sql_exception", ignoreCase = true)

                val isSuccess = !hasPhpError && (
                        rawResponse.contains("\"success\":true", ignoreCase = true) ||
                                rawResponse.contains("thanh cong", ignoreCase = true) ||
                                rawResponse.contains("thành công", ignoreCase = true)
                        )

                if (isSuccess) {
                    cartItems = emptyList()
                    orderSuccessMessage = "Đặt hàng thành công"
                    onSuccess("Đặt hàng thành công")
                } else {
                    onError(rawResponse.ifBlank { "Đặt hàng không thành công" })
                }
            } catch (e: Exception) {
                onError("Lỗi đặt hàng: ${e.localizedMessage}")
            }
        }
    }
}