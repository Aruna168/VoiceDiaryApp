package com.lexidiary.app.network.model

data class RegisterRequest(
    val firebaseUid: String,
    val email: String,
    val deviceId: String,
    val deviceName: String
)

data class RegisterResponse(
    val success: Boolean,
    val message: String
)

data class LoginRequest(
    val firebaseUid: String,
    val email: String,
    val deviceId: String,
    val deviceName: String
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val sessionToken: String,
    val devices: List<DeviceSession>
)

data class SessionCheckRequest(
    val firebaseUid: String,
    val sessionToken: String
)

data class SessionCheckResponse(
    val valid: Boolean,
    val devices: List<DeviceSession>
)

data class DeviceSession(
    val deviceId: String,
    val deviceName: String,
    val ip: String?,
    val lastActive: String
)

















