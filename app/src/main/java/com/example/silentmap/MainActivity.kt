package com.example.silentmap

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.*


/**
 * Main activity
 */
 class MainActivity : AppCompatActivity(){


    var REQUESTING_LOCATION_UPDATES:Boolean = false
    var callbackGoogleMaps:(()->Unit)? = null

    var resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // There are no request codes
            val data: Intent? = result.data

        }
        finish();
        startActivity(intent);
    }



    /**
     * Override onCreate
     */
    @Override
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        val toolbar : Toolbar= findViewById (R.id.toolbar)
        setSupportActionBar(toolbar)

        val dbHelper = DBHelper(this)
        val location = Location("")
        location.latitude = 40.8804
        location.longitude = 14.6308

        initDrawer(dbHelper,toolbar)
        askPermission()
        var startButton = findViewById<RadioButton>(R.id.radioStart)
        var stopButton = findViewById<RadioButton>(R.id.radioStop)





        REQUESTING_LOCATION_UPDATES = loadUI()


        startButton.isChecked = REQUESTING_LOCATION_UPDATES == true
        stopButton.isChecked = REQUESTING_LOCATION_UPDATES == false
        startButton.setOnClickListener{
            Intent(this,LocationService::class.java).apply {
                action = LocationService.FOREGROUND_START
                REQUESTING_LOCATION_UPDATES = true

                startService(this)

            }
        }
        stopButton.setOnClickListener {
            Intent(this, LocationService::class.java).apply {
                action = LocationService.FOREGROUND_STOP
                REQUESTING_LOCATION_UPDATES = false
                startService(this)

            }
        }



    }


    fun addInRecyclerView(name:String){
        val drawerLayout = findViewById<DrawerLayout>(R.id.drawer_layout)
        val rvDrawer = drawerLayout.findViewById<RecyclerView>(R.id.rvDrawer)
        var adapter = rvDrawer.adapter as ListRecyclerAdapter
        adapter.dataset.add(name)
        adapter.notifyItemInserted(adapter.itemCount-1)


    }

    fun initDrawer(db:DBHelper,toolbar:Toolbar){
        val drawerLayout = findViewById<DrawerLayout>(R.id.drawer_layout)
        val rvDrawer = drawerLayout.findViewById<RecyclerView>(R.id.rvDrawer)
        var list = db.getNames()
        Log.i("LIST NAMES",list.toString())

        rvDrawer.layoutManager = LinearLayoutManager(this)
        val adapter = ListRecyclerAdapter(list, applicationContext)
        adapter.callback = {
            callbackGoogleMaps?.invoke()
        }
        rvDrawer.adapter = adapter
        val drawerToggle = object:ActionBarDrawerToggle(this,drawerLayout,toolbar,R.string.drawer_open,R.string.drawer_close){
            override fun onDrawerClosed(drawerView: View) {

                super.onDrawerClosed(drawerView)

            }
            override fun onDrawerOpened(drawerView: View) {
                super.onDrawerOpened(drawerView)
            }
        }


        drawerLayout.addDrawerListener(drawerToggle)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeButtonEnabled(true)

        drawerToggle.syncState()
    }




    /**
     * Create manu options
     */
    @Override
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_items,menu)
        return super.onCreateOptionsMenu(menu)
    }



    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        saveUI(REQUESTING_LOCATION_UPDATES)
    }


    /**
     * Permissions for localization
     */

    fun askPermission() {
        val locationPermissionRequest = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()
        ){ permissions->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                when{
                    permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION,false) -> {
                        alert(getString(R.string.PERMISSION_GRANTED),Toast.LENGTH_LONG)
                        requestNotificationPolicyAcccess(resultLauncher)
                        Log.i("LocationPermission",(!applicationContext.hasLocationPermission()).toString())
                    }
                    permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION,false) -> {
                        alert(getString(R.string.PERMISSION_GRANTED),Toast.LENGTH_LONG)
                        Log.i("LocationPermission",applicationContext.hasLocationPermission().toString())
                    }
                    else ->{
                        alert(getString(R.string.PERMISSION_NOT_GRANTED),Toast.LENGTH_LONG)
                    }
                }
            }
        }
        locationPermissionRequest.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION))

    }



    /**
     * Make an a Toast alert
     */
    fun alert(msg:String,duration:Int){
        Toast.makeText(this,msg,duration).show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            android.R.id.home -> {
                val drawerLayout = findViewById<DrawerLayout>(R.id.drawer_layout)
                openCloseNavigationDrawer(drawerLayout)
                return true
            }
            R.id.menu_item_settings -> {
                val intent = Intent(this,SettingsActivity::class.java)
                startActivity(intent)
                return true
            }
        }

        return super.onOptionsItemSelected(item)
    }
    fun openCloseNavigationDrawer(drawer_layout: DrawerLayout) {
        if (drawer_layout.isDrawerOpen(GravityCompat.START)) {
            drawer_layout.closeDrawer(GravityCompat.START)
        } else {
            drawer_layout.openDrawer(GravityCompat.START)
        }
    }

}
