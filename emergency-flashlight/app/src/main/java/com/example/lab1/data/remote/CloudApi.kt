package com.example.lab1.data.remote

import com.example.lab1.domain.model.*
import com.example.lab1.domain.rule.*
import com.example.lab1.data.local.*
import com.example.lab1.data.remote.*

import com.example.lab1.data.logging.AppLog as Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import com.example.lab1.BuildConfig
import java.util.concurrent.TimeUnit

/** Firebase Realtime Database answers a POST with the generated key: {"name": "-Oabc..."}. */
data class UploadResponse(val name: String)

/** Cloud-to-device node control/flashlight, written from the Firebase console (true = ON, false = OFF). */
data class ControlResponse(val flashlight: Boolean? = null)

interface CloudApi {
    /** Appends one record under /readings. A failed status code or no network throws. */
    @PUT("readings/{eventId}.json")
    suspend fun upload(@Path("eventId") eventId: String, @Body payload: SensorPayload)

    /**
     * Reads the whole /control node. Firebase answers "null" when the node does not exist, so the body
     * is wrapped in Response: a nullable body type is not accepted by Retrofit for a suspend call.
     */
    @GET("control.json")
    suspend fun readControl(): Response<ControlResponse?>
}

object CloudApiFactory {
    fun create(context: android.content.Context, baseUrl: String = CloudConfig.BASE_URL): CloudApi {
        val logging = HttpLoggingInterceptor { message -> Log.i(CloudConfig.TAG, message) }
            .setLevel(if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE)
        val client = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .addInterceptor(FirebaseSession(context))
            .build()
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CloudApi::class.java)
    }
}
