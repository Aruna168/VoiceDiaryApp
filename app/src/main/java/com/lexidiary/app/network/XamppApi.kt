package com.lexidiary.app.network

import com.lexidiary.app.network.model.EntryUploadRequest
import com.lexidiary.app.network.model.EntryUploadResponse
import com.lexidiary.app.network.model.DeviceSession
import com.lexidiary.app.network.model.LoginRequest
import com.lexidiary.app.network.model.LoginResponse
import com.lexidiary.app.network.model.RegisterRequest
import com.lexidiary.app.network.model.RegisterResponse
import com.lexidiary.app.network.model.SessionCheckRequest
import com.lexidiary.app.network.model.SessionCheckResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface XamppApi {
    @POST("api/entries/upload")
    suspend fun uploadEntry(@Body request: EntryUploadRequest): Response<EntryUploadResponse>

    @POST("auth/register.php")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login.php")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/session_check.php")
    suspend fun sessionCheck(@Body request: SessionCheckRequest): Response<SessionCheckResponse>

    @POST("auth/logout_device.php")
    suspend fun logoutDevice(@Body request: SessionCheckRequest): Response<SessionCheckResponse>
}

object XamppServiceLocator {
    fun createApi(baseUrl: String): XamppApi {
        val client = okhttp3.OkHttpClient.Builder()
            .addInterceptor(okhttp3.logging.HttpLoggingInterceptor().apply {
                level = okhttp3.logging.HttpLoggingInterceptor.Level.BASIC
            })
            .build()

        val retrofit = retrofit2.Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(retrofit2.converter.moshi.MoshiConverterFactory.create())
            .build()
        return retrofit.create(XamppApi::class.java)
    }
}


