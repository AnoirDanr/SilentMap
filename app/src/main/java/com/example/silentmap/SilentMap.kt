package com.example.silentmap

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class SilentMap: Application() {

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            var channel = NotificationChannel(
                "location",
                LocationClient.LocationConstants.NOTIFICATION_TITLE,
                NotificationManager.IMPORTANCE_LOW
            )

            var channelInfo = NotificationChannel(
            LocationClient.LocationConstants.LOCATION_INFO_CHANNEL,
            LocationClient.LocationConstants.NOTIFICATION_INFO_TITLE,
            NotificationManager.IMPORTANCE_DEFAULT
            )



            val mNotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            mNotificationManager.createNotificationChannel(channel)
            mNotificationManager.createNotificationChannel(channelInfo)

        }






    }

}