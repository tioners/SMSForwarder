// 文件: app/src/main/java/com/smsforwarder/utils/PermissionUtils.kt
package com.smsforwarder.utils

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object PermissionUtils {
    private const val REQUEST_SMS_PERMISSION = 100
    private const val REQUEST_NOTIFICATION_PERMISSION = 101
    
    private val REQUIRED_PERMISSIONS = mutableListOf(
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.READ_SMS,
        Manifest.permission.INTERNET,
        Manifest.permission.FOREGROUND_SERVICE
    ).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }.toTypedArray()
    
    fun checkPermissions(activity: Activity): Boolean {
        val missingPermissions = REQUIRED_PERMISSIONS.filter {
            ContextCompat.checkSelfPermission(activity, it) != PackageManager.PERMISSION_GRANTED
        }
        
        return if (missingPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(activity, missingPermissions.toTypedArray(), REQUEST_SMS_PERMISSION)
            false
        } else {
            true
        }
    }
    
    fun requestIgnoreBatteryOptimization(activity: Activity) {
        val pm = activity.getSystemService(PowerManager::class.java)
        if (!pm.isIgnoringBatteryOptimizations(activity.packageName)) {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${activity.packageName}")
            }
            activity.startActivity(intent)
        }
    }
    
    fun handlePermissionResult(activity: Activity, requestCode: Int, grantResults: IntArray): Boolean {
        if (requestCode == REQUEST_SMS_PERMISSION) {
            val allGranted = grantResults.all { it == PackageManager.PERMISSION_GRANTED }
            if (allGranted) {
                PrefManager.setSmsPermissionGranted(activity, true)
                requestIgnoreBatteryOptimization(activity)
            }
            return allGranted
        }
        return false
    }
}