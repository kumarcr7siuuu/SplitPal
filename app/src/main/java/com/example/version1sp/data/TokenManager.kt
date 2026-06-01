package com.example.version1sp.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Singleton for managing authentication tokens with encrypted persistent storage.
 */
object TokenManager {
    private const val PHONE_NUMBER = "phone_number"
    private const val PREFS_NAME = "splitpal_secure_prefs"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"

    private var prefs: SharedPreferences? = null

    /**
     * Initialize TokenManager with application context.
     * Call this in Application.onCreate() or MainActivity.onCreate().
     */
    fun init(context: Context) {
        if (prefs == null) {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            prefs = EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }
    }
    fun setPhoneNumber(phoneNumber: String?){
        prefs?.edit()?.apply{
            if (phoneNumber!=null) putString(PHONE_NUMBER,phoneNumber)else remove(PHONE_NUMBER)
            apply()
        }
    }

    fun setTokens(access: String?, refresh: String?) {
        prefs?.edit()?.apply {
            if (access != null) putString(KEY_ACCESS_TOKEN, access) else remove(KEY_ACCESS_TOKEN)
            if (refresh != null) putString(KEY_REFRESH_TOKEN, refresh) else remove(KEY_REFRESH_TOKEN)
            apply()
        }
    }

    fun getPhoneNumber():String?=prefs?.getString(PHONE_NUMBER,null)

    fun getAccessToken(): String? = prefs?.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = prefs?.getString(KEY_REFRESH_TOKEN, null)

    fun clearTokens() {
        prefs?.edit()?.clear()?.apply()
    }

    fun hasValidToken(): Boolean = !getAccessToken().isNullOrBlank()

    // Default Payment App Persistence
    private const val KEY_DEFAULT_PAYMENT_APP = "default_payment_app"

    fun saveDefaultPaymentApp(packageName: String) {
        prefs?.edit()?.putString(KEY_DEFAULT_PAYMENT_APP, packageName)?.apply()
    }

    fun getDefaultPaymentApp(): String? = prefs?.getString(KEY_DEFAULT_PAYMENT_APP, null)
    
    fun clearDefaultPaymentApp() {
        prefs?.edit()?.remove(KEY_DEFAULT_PAYMENT_APP)?.apply()
    }
}
