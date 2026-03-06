package com.example.silentmap

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.location.Location
import java.util.LinkedList

class DBHelper(var context:Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {





    override fun onCreate(db: SQLiteDatabase?) {

        db?.execSQL(createTable())

    }

    override fun onUpgrade(db: SQLiteDatabase?,
                           oldVersion: Int,
                           newVersion: Int) {

    }

    private fun createTable():String{
        return "CREATE TABLE $TABLE_NAME (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,"+
                "$COLUMN_NAME VARCHAR(128),"+
                "$COLUMN_LATITUDE REAL,"+
                "$COLUMN_LONGITUDE REAL )"
    }


    fun readData():LinkedList<Marker>{
        val positions :  LinkedList<Marker> = LinkedList()
        val db = this.readableDatabase
        val query = "Select * from $TABLE_NAME"
        val cursor = db.rawQuery(query,null)

        val nameIndex = cursor.getColumnIndex(COLUMN_NAME)
        val latitudeIndex = cursor.getColumnIndex(COLUMN_LATITUDE)
        val longitudeIndex = cursor.getColumnIndex(COLUMN_LONGITUDE)

        if(cursor.moveToFirst()){
            do{
                val location = Location("")
                val marker = Marker(cursor.getString(nameIndex),location)
                marker.location.latitude = cursor.getDouble(latitudeIndex)
                marker.location.longitude = cursor.getDouble(longitudeIndex)
                positions.add(marker)
            }while(cursor.moveToNext())
        }
        return positions
    }

    fun deleteDataByName(name:String){
        val db = this.writableDatabase
        db.delete(TABLE_NAME,"$COLUMN_NAME = ?",arrayOf(name))

    }


    fun getDataByName(name:String):LinkedList<Marker>{
        val positions :  LinkedList<Marker> = LinkedList()
        val db = this.readableDatabase
        val query = "Select * from $TABLE_NAME WHERE  $COLUMN_NAME = $name"
        val cursor = db.rawQuery(query,null)

        val nameIndex = cursor.getColumnIndex(COLUMN_NAME)
        val latitudeIndex = cursor.getColumnIndex(COLUMN_LATITUDE)
        val longitudeIndex = cursor.getColumnIndex(COLUMN_LONGITUDE)

        if(cursor.moveToFirst()){
            do{
                val location = Location("")
                val marker = Marker(cursor.getString(nameIndex),location)
                marker.location.latitude = cursor.getDouble(latitudeIndex)
                marker.location.longitude = cursor.getDouble(longitudeIndex)
                positions.add(marker)
            }while(cursor.moveToNext())
        }
        return positions
    }

    fun getNames():ArrayList<String>{
        val positionsName :  ArrayList<String> = ArrayList()
        val db = this.readableDatabase
        val query = "Select $COLUMN_NAME from $TABLE_NAME "
        val cursor = db.rawQuery(query,null)
        val nameIndex = cursor.getColumnIndex(COLUMN_NAME)
        if(cursor.moveToFirst()){
            do{
                val positionName = cursor.getString(nameIndex)
                positionsName.add(positionName)
            }while(cursor.moveToNext())
        }
        return positionsName
    }



    fun addData(marker:Marker){
        val db = this.writableDatabase

        val values = ContentValues().apply {
            put(COLUMN_NAME,marker.name)
            put(COLUMN_LATITUDE,marker.location.latitude)
            put(COLUMN_LONGITUDE,marker.location.longitude)
        }

        db.insert(TABLE_NAME,null,values)
    }

    companion object{
        const val DATABASE_VERSION = 1
        const val DATABASE_NAME="positions.db"
        //Table name
        const val TABLE_NAME = "Positions"
        //Columns
        const val COLUMN_ID = "id"
        const val COLUMN_NAME=  "name"
        const val COLUMN_LATITUDE ="latitude"
        const val COLUMN_LONGITUDE = "longitude"
    }
}