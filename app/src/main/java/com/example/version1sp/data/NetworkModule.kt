package com.example.version1sp.data

import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkModule {
//  ── Choose one based on your connection ──────────────────────────────────
//  private const val BASE_URL = "http://localhost:8085/"       // USB + adb reverse tcp:8085 tcp:8085
//    private const val BASE_URL = "http://10.0.2.2:8000/"       // Android Emulator
  private const val BASE_URL = "http://10.10.101.121:8050/"  // USB Network Adapter (check ipconfig)
//  private const val BASE_URL = "http://172.20.10.2:8085/"    // Mobile Hotspot
//    private const val BASE_URL = "http://localhost:8085/"
    /**
     * Interceptor that attaches Bearer token to every request.
     */
    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val builder = original.newBuilder()
        TokenManager.getAccessToken()?.let { token ->
            builder.header("Authorization", "Bearer $token")
        }
        chain.proceed(builder.build())
    }

    /**
     * Authenticator that handles 401 responses by refreshing the token and retrying.
     */
    private val tokenAuthenticator = object : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            // Don't retry if we've already failed multiple times
            if (responseCount(response) >= 2) {
                return null
            }

            // Don't try to refresh if this is already a refresh request
            if (response.request.url.encodedPath.contains("auth/refresh")) {
                return null
            }

            val refreshToken = TokenManager.getRefreshToken() ?: return null

            // Synchronously refresh the token (with lock to prevent concurrent refreshes)
            val newTokens = synchronized(this) {
                runBlocking {
                    try {
                        val refreshResponse = refreshApi.refreshToken(RefreshTokenRequest(refreshToken))
                        TokenManager.setTokens(refreshResponse.secureToken, refreshResponse.refreshToken)
                        refreshResponse.secureToken
                    } catch (e: Exception) {
                        TokenManager.clearTokens()
                        null
                    }
                }
            }

            return if (newTokens != null) {
                response.request.newBuilder()
                    .header("Authorization", "Bearer $newTokens")
                    .build()
            } else {
                null
            }
        }

        private fun responseCount(response: Response): Int {
            var count = 1
            var prior = response.priorResponse
            while (prior != null) {
                count++
                prior = prior.priorResponse
            }
            return count
        }
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (com.example.version1sp.BuildConfig.DEBUG)
            HttpLoggingInterceptor.Level.BODY
        else
            HttpLoggingInterceptor.Level.NONE
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(authInterceptor)
        .authenticator(tokenAuthenticator)
        .build()

    // Separate client for refresh calls (no authenticator to avoid loop)
    private val refreshClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // Separate API for refresh calls
    private val refreshApi: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(refreshClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // Convenience method to set token (for backward compatibility)
    fun setToken(token: String) {
        TokenManager.setTokens(token, TokenManager.getRefreshToken())
    }
}
