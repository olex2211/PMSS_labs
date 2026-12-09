package com.example.lab1.data.logging
import android.util.Log
import com.example.lab1.BuildConfig
/** Diagnostics are deliberately absent in release builds. */
object AppLog {
 fun i(tag:String,message:String) { if(BuildConfig.DEBUG) Log.i(tag,message) }
 fun d(tag:String,message:String) { if(BuildConfig.DEBUG) Log.d(tag,message) }
 fun w(tag:String,message:String,error:Throwable?=null) { if(BuildConfig.DEBUG) Log.w(tag,message,error) }
 fun e(tag:String,message:String,error:Throwable) { if(BuildConfig.DEBUG) Log.e(tag,message,error) }
}
