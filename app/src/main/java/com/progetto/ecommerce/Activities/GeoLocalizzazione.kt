package com.progetto.ecommerce.Activities

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.progetto.ecommerce.R
import com.progetto.ecommerce.databinding.ActivityGeoLocalizzazioneBinding
import java.util.Locale

class GeoLocalizzazione : AppCompatActivity(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener {

    private lateinit var mMap: GoogleMap
    private lateinit var lastLocation: Location
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient


    companion object{
        private const val LOCATION_REQUEST_CODE = 1
        private const val TAG = "GeoLocalizzazione" // Per i log di debug
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_geo_localizzazione)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        mMap.uiSettings.isZoomControlsEnabled = true
        mMap.setOnMarkerClickListener(this)
        setupMap()
    }

    private fun setupMap() {

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_REQUEST_CODE)
            return
        }
        mMap.isMyLocationEnabled = true
        fusedLocationProviderClient.lastLocation.addOnSuccessListener(this) { location->
            if(location != null){
                lastLocation = location
                val coordinateCorrenti = LatLng(location.latitude, location.longitude) //-> rileva latitudine e longitudine di default di google (se il dispositivo avesse il gps dovrebbe rilevare la posizione corrente)
                //val palermo = LatLng(38.10442980460645, 13.34962143943198) // latitudine e longitudine personalizzati per localizzazione università di palermo
                placeMarkerOnMap(coordinateCorrenti)
                //placeMarkerOnMap(palermo)
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(coordinateCorrenti, 12f)) // Zoom sul marker palermo

                // Ottengo l'indirizzo completo dalle coordinate correnti di longitudine e latitudine e lo salvo in una variabile;  poi memorizzo la stringa nelle sharedPreferences
                val indirizzoCorrente = getIndirizzoDaLatELog(this, coordinateCorrenti.latitude, coordinateCorrenti.longitude)
                Log.i(TAG, "Indirizzo ottenuto da lat e long: $indirizzoCorrente") // Log di debug
                mostraToast("La posizione corrente è stata salvata con successo!")
                salvaNelleSharedPreferences(this, indirizzoCorrente)
            }
        }
    }

    private fun placeMarkerOnMap(currentLatLong: LatLng) {
        val marketOptions = MarkerOptions().position(currentLatLong)
        marketOptions.title("$currentLatLong")
        mMap.addMarker(marketOptions)
    }

    // Salvo la stringa contenente le info complete dell'indirizzo rilevato nelle sharedPrefereces (poi lo formatterò per riempire gli eText nel fragment Configura Indirizzo)
    private fun salvaNelleSharedPreferences(context: Context, indirizzoCorrente: String){
        val sharedPreferences: SharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val editor: SharedPreferences.Editor = sharedPreferences.edit()
        editor.putString("indirizzoCorrente", indirizzoCorrente)
        editor.apply()
        Log.i(TAG, "Indirizzo salvato nelle SharedPreferences: $indirizzoCorrente")
    }



    // Gli emulatori Android hanno una posizione GPS predefinita che è impostata su Mountain View, CA 94043, dove si trova la sede di google.
    // Se vuoi testare la funzionalità di localizzazione della tua app con un emulatore, puoi cambiare la posizione GPS predefinita dell’emulatore. Ecco come puoi farlo:
    //
    //Avvia il tuo emulatore e clicca sul pulsante ... (più opzioni) nella barra laterale destra.
    //Nel pannello che si apre, seleziona Location.
    //In Location, puoi inserire le coordinate GPS che desideri e cliccare su Send per impostare la posizione dell’emulatore su quelle coordinate.



    private fun getIndirizzoDaLatELog(context: Context, latitude: Double, longitude: Double):String{
        val geocoder = Geocoder(context, Locale.getDefault())
        val indirizzi: List<Address>?
        val indirizzo: Address?
        var testoIndirizzo = ""

        try{
            indirizzi = geocoder.getFromLocation(latitude,longitude,1)
            if(!indirizzi.isNullOrEmpty()){
                indirizzo = indirizzi[0]
                testoIndirizzo = indirizzo.getAddressLine(0) ?: ""
            }
        } catch (e: Exception){
            e.printStackTrace()
        }
        return testoIndirizzo
    }


    private fun mostraToast(messaggio: String) {
        Toast.makeText(this, messaggio, Toast.LENGTH_SHORT).show()
    }

    override fun onMarkerClick(p0: Marker) = false
}