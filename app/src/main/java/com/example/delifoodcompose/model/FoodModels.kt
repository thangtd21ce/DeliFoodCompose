package com.example.delifoodcompose.model

data class FoodResponse(
    val success: Boolean,
    val message: String,
    val result: List<FoodItem>? = emptyList()
)

data class FoodItem(
    val id: String,
    val tensp: String,
    val giasp: String,
    val hinhanh: String,
    val mota: String,
    val loai: String
)

data class CartItem(
    val food: FoodItem,
    val quantity: Int = 1
)

data class UserResponse(
    val success: Boolean,
    val message: String,
    val result: List<User>? = emptyList()
)

data class User(
    val id: String = "",
    val email: String = "",
    val username: String = "",
    val mobile: String = ""
)

data class OrderDetailItem(
    val idsp: String,
    val tensp: String,
    val giasp: String,
    val soluong: Int
)
data class CategoryResponse(
    val success: Boolean,
    val message: String,
    val result: List<CategoryItem>? = emptyList()
)

data class CategoryItem(
    val id: String = "",
    val tensanpham: String = "",
    val hinhanh: String = ""
)