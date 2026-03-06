package com.example.silentmap

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher

fun MainActivity.requestNotificationPolicyAcccess(result: ActivityResultLauncher<Intent>){
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
        && !(getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).isNotificationPolicyAccessGranted) {
        val intent = Intent(
            Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
        result.launch(intent)
    }
}