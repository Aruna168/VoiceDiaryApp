package com.lexidiary.app.auth

import android.content.Context
import android.os.Build
// import com.google.firebase.auth.FirebaseAuth
import com.lexidiary.app.BuildConfig
import com.lexidiary.app.network.XamppServiceLocator
import com.lexidiary.app.network.model.LoginRequest
import com.lexidiary.app.network.model.RegisterRequest
import com.lexidiary.app.network.model.SessionCheckRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class SessionRepository(private val context: Context, private val authManager: Any) { // Temporarily changed to Any
    private val api = XamppServiceLocator.createApi(BuildConfig.XAMPP_BASE_URL)

    fun getDeviceId(): String = android.provider.Settings.Secure.getString(context.contentResolver, android.provider.Settings.Secure.ANDROID_ID) ?: UUID.randomUUID().toString()
    fun getDeviceName(): String = Build.MODEL ?: "Android Device"

    suspend fun registerIfNeeded() = withContext(Dispatchers.IO) {
        // Firebase auth temporarily disabled
        // val user = FirebaseAuth.getInstance().currentUser ?: return@withContext
        // val req = RegisterRequest(user.uid, user.email ?: "", getDeviceId(), getDeviceName())
        // runCatching { api.register(req) }
    }

    suspend fun loginToBackend(): String? = withContext(Dispatchers.IO) {
        // Firebase auth temporarily disabled
        // val user = FirebaseAuth.getInstance().currentUser ?: return@withContext null
        // val res = api.login(LoginRequest(user.uid, user.email ?: "", getDeviceId(), getDeviceName()))
        // if (res.isSuccessful) {
        //     val body = res.body()
        //     if (body != null && body.success) {
        //         authManager.saveLocalSession(body.sessionToken, rememberMe = true)
        //         return@withContext body.sessionToken
        //     }
        // }
        null
    }

    suspend fun sessionCheck(): Boolean = withContext(Dispatchers.IO) {
        // Firebase auth temporarily disabled
        // val user = FirebaseAuth.getInstance().currentUser ?: return@withContext false
        // val token = authManager.getLocalSession() ?: return@withContext false
        // val res = api.sessionCheck(SessionCheckRequest(user.uid, token))
        // res.isSuccessful && (res.body()?.valid == true)
        false
    }
}





