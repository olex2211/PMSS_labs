package com.example.lab1.data.remote
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

/** Cloud-to-device node control/flashlight, written from the Firebase console (true = ON, false = OFF). */
data class ControlResponse(val flashlight: Boolean? = null)

interface CloudApi {
    /** Writes to the stable path for this event, including on retries. A failed status code or no network throws. */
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
