package com.example.unitedpoultry.network.retrofit

import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.unitedpoultry.BuildConfig
import com.example.unitedpoultry.Splash.SplashActivity
import com.example.unitedpoultry.network.api.ApiInterface
import com.example.unitedpoultry.util.AppConstants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit


fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {

    return Retrofit.Builder()
        .baseUrl(AppConstants.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}

// Calls that are made before the user has a session; a 401 from these means
// wrong credentials or OTP, not an expired session.
private val AUTH_PATHS = listOf("login", "admin/forgot-password", "admin/verify-otp", "admin/reset-password")
private val sessionLock = Any()

/**
 * Returns true only for the first 401 received with the current token, and clears the
 * in-memory token so other requests that fail with the same token don't log out again.
 */
private fun isSessionExpired(path: String, sentToken: String): Boolean {
    if (sentToken.isBlank() || AUTH_PATHS.any { path.endsWith("/$it") }) return false
    synchronized(sessionLock) {
        if (AppConstants.AUTH_TOKEN != sentToken) return false
        AppConstants.AUTH_TOKEN = ""
        return true
    }
}

fun provideOkHttpClient(context: Context): OkHttpClient {

    // Log requests only in debug builds, and never log the auth token.
    val interceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        redactHeader("Authorization")
    }
    return OkHttpClient.Builder()
        .addInterceptor(interceptor)
        .addInterceptor { chain ->
            val original = chain.request()
            val request = original.newBuilder()

            val token = AppConstants.AUTH_TOKEN
            //request.addHeader("Authorization", AppConstants.Bearer + " " + AppConstants.AUTH_TOKEN)
            request.addHeader("Authorization", token)
            request.addHeader("Accept", "application/json")
            val response = chain.proceed(request.build())

            if (response.code == 401 && isSessionExpired(original.url.encodedPath, token)) {
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Your session has expired!, Please Login again", Toast.LENGTH_LONG).show()
                    val i = Intent(context, SplashActivity::class.java)
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    i.putExtra("response",401)
                    context.startActivity(i)
                }
            }
            response

        }

        .connectTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .cache(null)
        .build()

}

fun provideRetrofitInterface(retrofit: Retrofit): ApiInterface = retrofit.create(ApiInterface::class.java)
