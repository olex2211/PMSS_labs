package com.example.lab1.data.remote
import android.content.Context
import com.example.lab1.BuildConfig
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
/** Per-installation Firebase guest identity. Tokens stay in app-private storage and never enter logs. */
class FirebaseSession(context: Context) : Interceptor {
 private val prefs=context.getSharedPreferences("firebase_session",Context.MODE_PRIVATE)
 private val client=OkHttpClient.Builder().callTimeout(15,TimeUnit.SECONDS).build()
 @Synchronized private fun session(): Pair<String,String> {
  val apiKey = BuildConfig.FIREBASE_API_KEY
  if (apiKey.isEmpty()) throw IOException("Firebase API key is not configured")
  if(prefs.getLong("expires",0)>System.currentTimeMillis()) return prefs.getString("uid","")!! to prefs.getString("token","")!!
  val refresh=prefs.getString("refresh",null)
  val request=if(refresh==null) Request.Builder().url("https://identitytoolkit.googleapis.com/v1/accounts:signUp?key="+apiKey).post("{\"returnSecureToken\":true}".toRequestBody("application/json".toMediaType())).build()
  else Request.Builder().url("https://securetoken.googleapis.com/v1/token?key="+apiKey).post(FormBody.Builder().add("grant_type","refresh_token").add("refresh_token",refresh).build()).build()
  val json=client.newCall(request).execute().use { response -> if(!response.isSuccessful) throw IOException("Firebase authentication HTTP ${response.code}"); JSONObject(response.body?.string() ?: throw IOException("Empty authentication response")) }
  val uid=json.getString(if(refresh==null) "localId" else "user_id")
  val token=json.getString(if(refresh==null) "idToken" else "id_token")
  val next=json.getString(if(refresh==null) "refreshToken" else "refresh_token")
  val ttl=json.getString(if(refresh==null) "expiresIn" else "expires_in").toLong()
  if(!prefs.edit().putString("uid",uid).putString("token",token).putString("refresh",next).putLong("expires",System.currentTimeMillis()+(ttl-60)*1000).commit()) throw IOException("Session persistence failed")
  return uid to token
 }
 override fun intercept(chain:Interceptor.Chain): Response {
  val (uid, token) = try {
      session()
  } catch (error: JSONException) {
      throw IOException("Invalid Firebase authentication response", error)
  } catch (error: NumberFormatException) {
      throw IOException("Invalid Firebase session lifetime", error)
  }
  val original = chain.request()
  val url=original.url.newBuilder().encodedPath("/users/"+uid+original.url.encodedPath).addQueryParameter("auth",token).build()
  return chain.proceed(original.newBuilder().url(url).build())
 }
}
