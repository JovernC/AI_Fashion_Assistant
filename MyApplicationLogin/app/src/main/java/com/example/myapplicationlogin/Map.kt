package com.example.myapplicationlogin

import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.model.RectangularBounds
import com.google.android.libraries.places.api.model.TypeFilter
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.FindCurrentPlaceRequest
import com.google.android.libraries.places.api.net.PlacesClient

class Map : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mapView: MapView
    private lateinit var googleMap: GoogleMap
    private lateinit var placesClient: PlacesClient
    private lateinit var searchEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var backButton: Button

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        mapView = findViewById(R.id.mapView)
        searchEditText = findViewById(R.id.searchEditText)
        searchButton = findViewById(R.id.searchButton)
        backButton = findViewById(R.id.backButton)

        Places.initialize(applicationContext, "AIzaSyDYMhJ_UlMTsizs53ZGfWcVj9nqr2jT7WE")
        placesClient = Places.createClient(this)

        mapView.onCreate(savedInstanceState)

        if (!Places.isInitialized()) {
            Log.e("MapActivity", "Places API is not initialized")
        } else {
            Log.i("MapActivity", "Places API initialized successfully")
        }

        // Check location permission and request if not granted
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            mapView.getMapAsync(this)
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }

        searchButton.setOnClickListener {
            searchNearbyShops(searchEditText.text.toString())
        }

        backButton.setOnClickListener {
            finish() // Go back to the previous activity.  Adjust as needed.
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap.isMyLocationEnabled = true
            getCurrentLocationWithFused { currentLocation ->
            currentLocation?.let {
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(it, 15f))
                    googleMap.addMarker(MarkerOptions().position(it).title("Your Location"))
                } ?: run {
                    moveToDefaultLocation()
                }
            }
        } else {
            moveToDefaultLocation()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            mapView.getMapAsync(this)
        } else {
            Toast.makeText(this, "Location permission is required to show your position", Toast.LENGTH_LONG).show()
        }
    }

    private fun moveToDefaultLocation() {
        val defaultLocation = LatLng(37.7749, -122.4194) // San Francisco
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12f))
    }

    private fun getCurrentLocation(callback: (LatLng?) -> Unit) {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            val placeFields = listOf(Place.Field.LAT_LNG)
            val request = FindCurrentPlaceRequest.newInstance(placeFields)

            val placeResponse = placesClient.findCurrentPlace(request)
            placeResponse.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val response = task.result
                    val latLng = response?.placeLikelihoods?.firstOrNull()?.place?.latLng
                    callback(latLng)
                } else {
                    val exception = task.exception
                    Log.e("MapActivity", "Could not find current place: ${exception?.message}")
                    callback(null)
                }
            }
        } else {
            Log.e("MapActivity", "Location permission not granted")
            callback(null)
        }
    }

    private fun searchNearbyShops(query: String) {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(this, "Location permission required for search", Toast.LENGTH_SHORT).show()
            return
        }

        getCurrentLocationWithFused { currentLocation ->
        currentLocation?.let {
                val bounds = calculateSearchBounds(it, 5000.0)
                val token = AutocompleteSessionToken.newInstance()

                val request = FindAutocompletePredictionsRequest.builder()
                    .setLocationBias(RectangularBounds.newInstance(bounds))
                    .setOrigin(it)
                    .setSessionToken(token)
                    .setQuery(query)
                    .setTypeFilter(TypeFilter.ESTABLISHMENT)
                    .build()

                placesClient.findAutocompletePredictions(request)
                    .addOnSuccessListener { response ->
                        if (response != null) {
                            displaySearchResults(response.autocompletePredictions)
                        } else {
                            Toast.makeText(this, "No results found", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .addOnFailureListener { exception ->
                        Log.e("MapActivity", "Error during Nearby Search: ${exception.message}")
                        Toast.makeText(this, "Search failed: ${exception.message}", Toast.LENGTH_SHORT).show()
                    }
            } ?: run {
                Toast.makeText(this, "Could not determine current location for search", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun calculateSearchBounds(location: LatLng, radius: Double): LatLngBounds {
        val southwest = LatLng(
            location.latitude - (radius / 111111),
            location.longitude - (radius / (111111 * Math.cos(Math.toRadians(location.latitude))))
        )
        val northeast = LatLng(
            location.latitude + (radius / 111111),
            location.longitude + (radius / (111111 * Math.cos(Math.toRadians(location.latitude))))
        )
        return LatLngBounds(southwest, northeast)
    }

    private fun displaySearchResults(predictions: List<com.google.android.libraries.places.api.model.AutocompletePrediction>) {
        googleMap.clear()

        predictions.forEach { prediction ->
            prediction.getPlaceDetails(placesClient) { place ->
                place?.latLng?.let { latLng ->
                    googleMap.addMarker(MarkerOptions().position(latLng).title(place.name))
                }
            }
        }
    }

    private fun com.google.android.libraries.places.api.model.AutocompletePrediction.getPlaceDetails(
        placesClient: PlacesClient,
        onDetailsRetrieved: (Place?) -> Unit
    ) {
        val placeId = this.placeId
        val placeFields = listOf(Place.Field.NAME, Place.Field.LAT_LNG)
        val request = com.google.android.libraries.places.api.net.FetchPlaceRequest.newInstance(placeId, placeFields)

        placesClient.fetchPlace(request)
            .addOnSuccessListener { response ->
                onDetailsRetrieved(response.place)
            }
            .addOnFailureListener { exception ->
                Log.e("MapActivity", "Error fetching place details: ${exception.message}")
                onDetailsRetrieved(null)
            }
    }

    private fun getCurrentLocationWithFused(callback: (LatLng?) -> Unit) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {

            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val latLng = LatLng(location.latitude, location.longitude)
                    callback(latLng)
                } else {
                    Log.e("MapActivity", "FusedLocationClient returned null")
                    callback(null)
                }
            }.addOnFailureListener {
                Log.e("MapActivity", "FusedLocationClient failed: ${it.message}")
                callback(null)
            }
        } else {
            callback(null)
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        mapView.onDestroy()
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }
}
