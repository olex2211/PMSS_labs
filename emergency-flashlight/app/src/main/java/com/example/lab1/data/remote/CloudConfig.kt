package com.example.lab1.data.remote

/** Database endpoint and sync intervals. FirebaseSession obtains its client key from BuildConfig. */
object CloudConfig {
    const val BASE_URL = "https://emergency-flashlight-lab-7-default-rtdb.firebaseio.com/"
    const val DEVICE_ID = "emergency-flashlight-16"
    const val SENSOR_TYPE = "accelerometer"

    /** Pending Room rows are sent to the cloud this often (and at once after a shake or when the network returns). */
    const val UPLOAD_INTERVAL_MS = 5_000L

    /** Polling period for control/flashlight. Lab 4 uses polling; a streaming listener would react sooner. */
    const val COMMAND_POLL_MS = 2_000L
    const val TAG = "FlashlightCloud"
}
