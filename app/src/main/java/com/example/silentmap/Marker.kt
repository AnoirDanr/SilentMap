package com.example.silentmap

import android.location.Location

class Marker(var name:String,var location:Location) {




    /**
     * Calculates the distance between 2 locations in meters
     */
    fun radius(locationB: Location) : Float{
        return location.distanceTo(locationB)
    }





}