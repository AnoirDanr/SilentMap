package com.example.silentmap

import android.content.Context
import android.location.Location
import androidx.appcompat.app.AppCompatActivity
import java.util.Hashtable
import java.util.TreeSet

class Utils {
    companion object {
        /**
         * Preferences
         */

        val REQUESTING_LOCATION_UPDATES_KEY = "REQUESTING_LOCATION_UPDATES"

        val container_preferences:Hashtable<String, Location> = Hashtable()


    }
}


fun AppCompatActivity.saveUI(isRequesting:Boolean){
    var preferences = this.getPreferences(Context.MODE_PRIVATE)
    preferences
        .edit()
        .putBoolean(Utils.REQUESTING_LOCATION_UPDATES_KEY,isRequesting)
        .apply()
}

fun AppCompatActivity.loadUI():Boolean{
    var preferences = this
        .getPreferences(Context.MODE_PRIVATE)
    return  preferences
        .getBoolean(Utils.REQUESTING_LOCATION_UPDATES_KEY,false)
}
