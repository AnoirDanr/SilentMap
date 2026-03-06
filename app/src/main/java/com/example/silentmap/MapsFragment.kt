package com.example.silentmap


import android.annotation.SuppressLint
import android.app.AlertDialog
import android.location.Address
import android.location.Geocoder
import android.location.Geocoder.GeocodeListener
import android.location.Location
import android.os.Build
import androidx.fragment.app.Fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.*
import androidx.annotation.RequiresApi

import androidx.core.widget.doOnTextChanged
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap

import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import java.util.*
import kotlin.collections.ArrayList


@Suppress("DEPRECATION")
class MapsFragment : Fragment() {


    private lateinit var searchLocations:AutoCompleteTextView
    var markerInAddMode = false

    @SuppressLint("MissingPermission", "InflateParams")
    private val callback = OnMapReadyCallback { googleMap ->





        var mainActivity = requireActivity() as MainActivity
        mainActivity.callbackGoogleMaps = {
            googleMap.reset()
        }

        val dbHelper = context?.let { DBHelper(it) }
        val listOfMarkers = dbHelper?.readData()

        val myLocationExists = googleMap.onMyLastLocation()
        if(!myLocationExists){

            val marker  = listOfMarkers?.pop()
            val location = marker?.location?.let {
                LatLng(it.latitude, it.longitude) }

            val zoom = 19.0f

            location?.let{googleMap
                .moveCamera(
                    CameraUpdateFactory
                        .newLatLngZoom(it, zoom))}

        }

        googleMap.createMarkersByList(listOfMarkers)

        val btnAdd = requireView().findViewById<ImageButton>(R.id.btnAdd)

        val array= Array(5) { i -> "Ciao${(i * i).toString()}" }

        val arrayAdapter = ArrayAdapter<String>(requireContext(), androidx.appcompat.R.layout.support_simple_spinner_dropdown_item,array.toList())
        arrayAdapter.setNotifyOnChange(true)
        searchLocations = requireView().findViewById(R.id.searchLocations)

        searchLocations.setAdapter(arrayAdapter)
        searchLocations.doOnTextChanged { text,start,before,count ->
            Log.i("ONTEXTCHANGE","ONTEXTCHANGED")
            if(text!= null && text.isNotEmpty()){

                val geocoder = Geocoder(requireContext(), Locale.ITALY)

                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                    geocoder.getLocationFromNameForMapsWithNewAPI(
                        text.toString(),
                        5,
                        arrayAdapter)
                    searchLocations.showDropDown()
                }else {
                    arrayAdapter.clear()
                    val listToSave = ArrayList<String>()
                    geocoder.getLocationFromNameForMapsWithLowerAPI(
                        text.toString(), 5
                    )?.forEach { address ->
                        listToSave.add(address.getAddressLine(0))
                    }
                    arrayAdapter.addAll(listToSave)
                    searchLocations.showDropDown()
                }
            }


        }




        searchLocations.setOnEditorActionListener { textView, actionId, _ ->
            val handled = false
            val isSearching=actionId == EditorInfo.IME_ACTION_SEARCH
            if(isSearching) {
                    val location = textView.text.toString()
                    val latLng = ArrayList<LatLng>()
                    val geocoder = Geocoder(requireContext(), Locale.ITALY)

                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                geocoder.getFromLocationName(location, 1,
                    (GeocodeListener { list->
                        val locationFound = LatLng(list[0].latitude,list[0].longitude)
                        latLng.add(0,locationFound)
                        activity?.runOnUiThread{
                            googleMap.moveCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                    latLng[0],
                                    googleMap.cameraPosition.zoom
                                )
                            )
                        }
                    })
                )else {
                  val addresses = geocoder.getFromLocationName(location,1)
                    if(addresses!=null) {
                        activity?.runOnUiThread {
                            googleMap.moveCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                    LatLng(addresses[0].latitude,addresses[0].longitude),
                                    14.0f
                                )
                            )
                        }
                    }
                }

                if(latLng.isNotEmpty()) {
                    googleMap.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            latLng[0],
                            14.0f
                        )
                    )
                    latLng.removeAt(0)
                }

            }
            handled
    }



        googleMap.setOnMapClickListener { marker->

            if(!markerInAddMode) {
                googleMap.addMarker(
                    MarkerOptions().position(marker).title("Marker da Aggiungere")
                )!!
                markerInAddMode = true
            } else{
                googleMap.reset()
                markerInAddMode = false
            }
        }

        googleMap.setOnInfoWindowCloseListener { _ ->
                val isBtnAddVisible = btnAdd?.visibility == View.VISIBLE

                if(isBtnAddVisible)
                    btnAdd?.visibility = View.GONE

        }


        googleMap.setOnMarkerClickListener { marker->
            if(marker.isInfoWindowShown){
                marker.hideInfoWindow()

                val isBtnAddVisible = btnAdd?.visibility == View.VISIBLE

                if(isBtnAddVisible)
                    btnAdd?.visibility = View.GONE


            }else{
                marker.showInfoWindow()
                val isMarkerAlreadyAdded = listOfMarkers?.filter { mMarker->
                    val latlng  = LatLng(mMarker.location.latitude,mMarker.location.longitude)
                    marker.position == latlng
                }?.isNotEmpty()
                if(isMarkerAlreadyAdded == false){
                    btnAdd?.setOnClickListener{

                            click->

                        val db = DBHelper(requireContext())


                        val layoutInflater = LayoutInflater.from(requireContext())
                        val view = layoutInflater.inflate(R.layout.alertlayout,null)
                        val textfield = view.findViewById<EditText>(R.id.textInput)


                        AlertDialog.Builder(requireContext())

                            .setView(view)
                            .setPositiveButton(android.R.string.ok){
                                _,_->


                                val location = Location("")
                                val activity = requireActivity() as MainActivity


                                location.latitude = marker.position.latitude
                                location.longitude = marker.position.longitude
                                activity.addInRecyclerView(textfield.text.toString())
                                db.addData(Marker(textfield.text.toString(),location))
                                googleMap.clear()
                                googleMap.createMarkersByList(db.readData())
                                markerInAddMode =false
                            }.setNegativeButton(android.R.string.cancel){
                                _,_->
                                googleMap.clear()
                                googleMap.createMarkersByList(db.readData())
                                markerInAddMode =false
                            }.show()
                    }
                        btnAdd?.visibility = View.VISIBLE

                }

            }





            true
        }
    }




    fun GoogleMap.reset(){
        clear()
        val db = DBHelper(requireContext())
        createMarkersByList(db.readData())
    }

   @RequiresApi(Build.VERSION_CODES.TIRAMISU)
   fun Geocoder.getLocationFromNameForMapsWithNewAPI(text:String, maxResult:Int,arrayAdapter: ArrayAdapter<String>) {


            this.getFromLocationName(
                text, maxResult,
                (GeocodeListener { list ->

                    activity?.runOnUiThread {
                        arrayAdapter.clear()
                        val listToSave = ArrayList<String>()
                        list.forEach{
                          address->
                            listToSave.add(address.getAddressLine(0))
                        }
                        arrayAdapter.addAll(listToSave)
                        Log.i("INSIDE THE SCOPE",listToSave.toString())
                    }

                })
            )

    }


    fun Geocoder.getLocationFromNameForMapsWithLowerAPI(text:String,maxResult:Int): MutableList<Address>? {
        return this.getFromLocationName(text,maxResult)

    }

    /*
    var addresses = geocoder.getFromLocationName(location,1)
            if(addresses!=null) {
                activity?.runOnUiThread {
                    googleMap.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(addresses[0].latitude,addresses[0].longitude),
                            14.0f
                        )
                    )
                }
            }
     */



    private fun GoogleMap.createMarkersByList(list:List<Marker>?):Boolean{
        if(list == null) return false
        list.forEach{
            marker->
            run {
                val markerLatLgn = LatLng(marker.location.latitude,
                    marker.location.longitude)
                val markerOptions =
                    MarkerOptions()
                        .position(markerLatLgn)
                        .title(marker.name).icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
                this.addMarker(markerOptions)
            }
        }
        return true

    }





    @SuppressLint("MissingPermission")
    fun GoogleMap.onMyLastLocation() : Boolean{
        var myLocationIsNull =  true
        if(context?.hasLocationPermission() == true) {
            activity?.let {
                val fusedLocationProviderClient: FusedLocationProviderClient =
                    LocationServices.getFusedLocationProviderClient(it)
                fusedLocationProviderClient.lastLocation.addOnSuccessListener {
                        myLocation ->
                    run {
                        isMyLocationEnabled = true
                        if(myLocation != null) {
                            val location = LatLng(myLocation.latitude, myLocation.longitude)
                            val zoom = 19.0f
                            this.moveCamera(CameraUpdateFactory.newLatLngZoom(location, zoom))
                            myLocationIsNull = false
                        }
                    }
                }

            }
        }
        return myLocationIsNull
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_maps, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment?





        mapFragment?.getMapAsync(callback)
    }
}
