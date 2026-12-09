package com.example.delifoodcompose.network

import com.example.delifoodcompose.model.CategoryResponse
import com.example.delifoodcompose.model.FoodResponse
import com.example.delifoodcompose.model.UserResponse
import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST

interface DeliFoodApi {
    @GET("getspnew.php")
    suspend fun getNewFoods(): FoodResponse

    @GET("loaisanpham.php")
    suspend fun getCategories(): CategoryResponse

    @FormUrlEncoded
    @POST("sanpham.php")
    suspend fun getFoodsByCategory(
        @Field("loai") loai: String
    ): String
    @FormUrlEncoded
    @POST("dangnhap.php")
    suspend fun login(
        @Field("email") email: String,
        @Field("pass") pass: String
    ): UserResponse

    @FormUrlEncoded
    @POST("dangky.php")
    suspend fun register(
        @Field("email") email: String,
        @Field("pass") pass: String,
        @Field("username") username: String,
        @Field("mobile") mobile: String
    ): UserResponse

    @FormUrlEncoded
    @POST("donhang.php")
    suspend fun createOrder(
        @Field("sdt") sdt: String,
        @Field("email") email: String,
        @Field("tongtien") tongtien: String,
        @Field("iduser") iduser: String,
        @Field("diachi") diachi: String,
        @Field("soluong") soluong: Int,
        @Field("chitiet") chitiet: String
    ): String
}


object RetrofitClient {
    private const val BASE_URL = "http://192.168.1.4/deliFood/"

    private val lenientGson = GsonBuilder()
        .setLenient()
        .create()

    val api: DeliFoodApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(lenientGson))
            .build()
            .create(DeliFoodApi::class.java)
    }
}