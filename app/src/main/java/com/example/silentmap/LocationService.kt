package com.example.silentmap
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.database.Cursor
import android.location.Location
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import android.provider.ContactsContract.Data
import android.provider.MediaStore.Audio
import android.util.Log
import androidx.preference.PreferenceManager
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import java.util.LinkedList

class LocationService : Service() {



    lateinit var mLocationClient:LocationClient
    lateinit var  db:DBHelper
    lateinit var preferences:SharedPreferences
    lateinit var mNotificationManager: NotificationManager




    private var mLocationCallback= object:LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            Log.i("New location result: ", locationResult.lastLocation.toString())
            locationResult.lastLocation?.let { onNewLocation(it) }
            //Log.i("New location result: ", locationResult.lastLocation.toString())
            super.onLocationResult(locationResult)
        }
    }


    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when(intent?.action){
            FOREGROUND_START -> start()
            FOREGROUND_STOP -> stop()
        }

        return super.onStartCommand(intent, flags, startId)
    }

    fun start(){
        Log.i("LocationService","STARTED")
        var mNotification = mLocationClient.notification(
            this,
            LocationClient.LocationConstants.NOTIFICATION_TITLE,
            "null",
            LocationClient.LocationConstants.LOCATION_CHANNEL ,
            true)


        db = DBHelper(this)
       mLocationClient.requestLocationUpdates(
           1000L,
           mLocationCallback)

        startForeground(1,mNotification.build())
        preferences = PreferenceManager.getDefaultSharedPreferences(applicationContext)
        mNotificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
    }




    private fun getTheTypeOfRing():Int{
        return when(preferences.getString("reply","")){
            getString(R.string.VIBRATE) -> AudioManager.RINGER_MODE_VIBRATE
            getString(R.string.NON_DISTURB) -> AudioManager.RINGER_MODE_SILENT
            else -> AudioManager.RINGER_MODE_VIBRATE
        }
    }




    fun onNewLocation(mLocation:Location){
        val positions = db.readData()
        var name = ""
        val isSilentZoneRadius= positions.filter{ marker ->
            val range = preferences.getString(LOCATION_RAY,"0")?.toInt() //Meters

            Log.i("PREFERENCE","RAY $range")
            var isInRadius = range.let{
                if (range != null) {
                    name = marker.name
                    marker.radius(mLocation)< range

                }else false

            }
            isInRadius

        }.isNotEmpty()

        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        val isAlreadySilent = audioManager.getStreamVolume(AudioManager.STREAM_RING) == 0

        var notification_2 = mLocationClient.notification(
            this,
            LocationClient.LocationConstants.NOTIFICATION_TITLE,
            LocationClient.LocationConstants.NOTIFICATION_TEXT+ isSilentZoneRadius,
            LocationClient.LocationConstants.LOCATION_CHANNEL,
            true
        ).build()



        var isNotifying =  preferences.getBoolean("Notifications",false)

        if(isSilentZoneRadius && !isAlreadySilent){




            audioManager.ringerMode = getTheTypeOfRing()


            var notification = mLocationClient.notification(
                this,
                LocationClient.LocationConstants.NOTIFICATION_INFO_TITLE,
                LocationClient.LocationConstants.NOTIFICATION_TEXT+ name,
                LocationClient.LocationConstants.LOCATION_INFO_CHANNEL,
                false
            ).build()


            mNotificationManager.notify(
                1,
                notification_2)
            if(isNotifying)
            mNotificationManager.notify(
                2,
                notification)

            Log.i("Silent mode --> ", isAlreadySilent.toString())
        }
        else if(!isSilentZoneRadius){




            audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL;
            mNotificationManager.notify(
                1,
                notification_2)
        }

    }


    fun stop(){
        Log.i("LocationService","STOP")
        mLocationClient.removeLocationUpdates(mLocationCallback)
     if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
         stopForeground(STOP_FOREGROUND_REMOVE)
     }

        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.i("LocationService","DESTROYED")
        mLocationClient.removeLocationUpdates(mLocationCallback)
    }



    override fun onCreate() {

        super.onCreate()

        mLocationClient = LocationClient(applicationContext,
            LocationServices.getFusedLocationProviderClient(applicationContext))
    }

    companion object {
        const val FOREGROUND_START = "FOREGROUND_START"
        const val FOREGROUND_STOP = "FOREGROUND_STOP"
        const val LOCATION_RAY = "ray"
    }


}