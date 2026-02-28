package com.abhi41.androiddeviceownerapp.service

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.util.Log
import com.abhi41.androiddeviceownerapp.AirTrolAdminReceiver
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class AirMessagingService : FirebaseMessagingService() {
    private val TAG = "AirMessagingService"
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        // We use 'data' payloads so the app handles it silently in the background
        if (remoteMessage.data.isNotEmpty()) {
            val command = remoteMessage.data["command"]
            Log.d(TAG, "Received command: $command")

            when(command){
                "lock_device" -> {
                    // Handle lock command
                    executeLockCommad()
                }
                "disable_camera" -> {
                    // Handle camera command
                    executeCameraToggle(true)
                }

            }
        }
    }

    private fun executeCameraToggle(disable: Boolean) {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComponent = ComponentName(this, AirTrolAdminReceiver::class.java)

        if (dpm.isDeviceOwnerApp(packageName)) {
            dpm.setCameraDisabled(adminComponent, disable)
        }
    }

    private fun executeLockCommad() {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComponent = ComponentName(this, AirTrolAdminReceiver::class.java)

        if (dpm.isAdminActive(adminComponent)) {
            dpm.lockNow()
            Log.d("DevtrolFCM", "Device locked successfully via cloud.")
        } else {
            Log.e("DevtrolFCM", "Failed to lock: App is not an active Device Admin.")
        }

    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("DevtrolFCM", "New FCM Token: $token")
    }
}