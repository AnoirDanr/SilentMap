package com.example.silentmap


import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.google.android.gms.tasks.Task


/**
 * Location client, constructor
 * @constructor(Context,FusedLocationProviderClient)
 */

class LocationClient(
    private val context: Context,
    private val mFusedLocationProviderClient:FusedLocationProviderClient,
    ) {




    /**
     * Requesting location updates
     */

    @SuppressLint("MissingPermission")
    fun requestLocationUpdates(interval:Long, locationCallback:LocationCallback){
        if(!context.hasLocationPermission()) {
            Log.i("permissionLocation",context.hasLocationPermission().toString())
            throw LocationPermissionNotFoundException("No location permission found")
        }


        var mLocationRequest =  LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, interval)
            .setWaitForAccurateLocation(false)
            .setMinUpdateIntervalMillis(interval)
            .setMaxUpdateDelayMillis(interval)
            .build()


        mFusedLocationProviderClient.requestLocationUpdates(mLocationRequest,locationCallback, Looper.getMainLooper())
    }

    fun  removeLocationUpdates(locationCallback: LocationCallback){
        Log.i("REMOVED_LOCATION_UPDATE","TRUE")
        mFusedLocationProviderClient.removeLocationUpdates(locationCallback)
    }

    /**
     *
     * Check if Gps is enabled
     */
    fun isGpsEnabled(manager:LocationManager):Boolean{
        return manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }

    /**
     * Check if network is enabled
     */

    fun isNetworkEnabled(manager:LocationManager):Boolean{
        return manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    /**
     * Get the last location
     */
    @SuppressLint("MissingPermission")
    fun getLastLocation(): Task<Location> {
        return mFusedLocationProviderClient.lastLocation
    }


    fun notification(context:Service,
                     title:String,
                     msg: String,
                     channel:String,
                     onGoing:Boolean) :
            NotificationCompat.Builder{
        return NotificationCompat.Builder(context, channel)
            .setContentTitle(title)
            .setContentText(msg)
            .setOngoing(onGoing)
            .setSmallIcon(R.drawable.ic_launcher_background)


    }


    object LocationConstants{
        const val LOCATION_CHANNEL= "location"
        const val LOCATION_INFO_CHANNEL = "location_info"
        const val NOTIFICATION_TITLE = "Requesting location updates..."
        const val NOTIFICATION_INFO_TITLE = "You are in the zone..."
        const val NOTIFICATION_TEXT = "Silent zone: "
    }



}


/**
 * Location permission not found exception
 */
class LocationPermissionNotFoundException(msg:String): Exception()

/**
 * Gps is not enabled exception
 */
class GpsNotEnabled(msg:String): Exception()

/**
 * The network is not enabled exception
 */
class NetworkNotEnabled(msg:String): Exception()