package com.example.zombie_app

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.scale
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import java.io.File
import org.osmdroid.views.overlay.Marker

class MapActivity : AppCompatActivity(), ObservateurOffres {

    private val LOCATION_PERMISSION_REQUEST = 1001

    lateinit var map : MapView
    lateinit var demandeButton : Button
    lateinit var voirDemandes : Button
    lateinit var voirChasseurs : Button
    lateinit var fusedLocationClient: FusedLocationProviderClient
    var offres = ModeleOffre.valeur
    var ec = Ecouteur()
    var aideEnable = false
    var phoneLocation = GeoPoint(45.5017, -73.5673)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        requestLocationPermission()

        // Fix Android 11+
        Configuration.getInstance().userAgentValue = packageName
        Configuration.getInstance().osmdroidBasePath = File(cacheDir, "osmdroid")
        Configuration.getInstance().osmdroidTileCache = File(cacheDir, "osmdroid/tiles")

        // Charger la config
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))

        setContentView(R.layout.activity_map)

        map = findViewById<MapView>(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        demandeButton = findViewById(R.id.demandeButton)
        voirDemandes = findViewById(R.id.voirDemandeButton)
        voirChasseurs = findViewById(R.id.voirChasseursButton)

        val controller = map.controller
        controller.setZoom(15.0)
        controller.setCenter(GeoPoint(phoneLocation)) // Montréal
        // controller.setCenter(GeoPoint(phoneLocation))

        for ( i in 0..offres!!.listsOffres.size - 1){
            var offre = offres!!.listsOffres.values.elementAt(i)
            if ( !offre.accompli){ addMarker(offre.position) }
        }

        map.overlays.add(object : org.osmdroid.views.overlay.Overlay() {
           override fun onSingleTapConfirmed(e: android.view.MotionEvent, mapView: org.osmdroid.views.MapView): Boolean {

                if ( aideEnable){

                    val proj = mapView.projection
                    val geoPoint = proj.fromPixels(e.x.toInt(), e.y.toInt())
                    val position = MarkerPosition(geoPoint.latitude, geoPoint.longitude)

                    ModeleOffre.markerTemp = position
                    aideEnable = false
                    val i = Intent(this@MapActivity, CreeOffreActivity::class.java)
                    startActivity(i)

                    return true
                }

                return false
            }
        })

        demandeButton.setOnClickListener{ aideEnable = true }
        voirDemandes.setOnClickListener {
            var i = Intent(this@MapActivity, OffreActivity::class.java)
            startActivity(i)
        }
        voirChasseurs.setOnClickListener {
            // var i = Intent(this@MapActivity, OffreActivity::class.java)
            // startActivity(i)
        }

    }

    fun addMarker(position : MarkerPosition) : Marker{
        var marker = Marker(map)

        val imgOriginal = ContextCompat.getDrawable(this, R.drawable.demandes_img)!!
        val bitmap = createBitmap(imgOriginal.intrinsicWidth, imgOriginal.intrinsicHeight)
        val canvas = Canvas(bitmap)
        imgOriginal.setBounds(0, 0, canvas.width, canvas.height)
        imgOriginal.draw(canvas)
        val resizedBitmap = bitmap.scale(200, 200)
        val resizedDrawable = resizedBitmap.toDrawable(resources)

        marker.position = GeoPoint(position.lattitude, position.longitude)
        marker.icon = resizedDrawable
        map.overlays.add(marker)
        map.invalidate()

        marker.setOnMarkerClickListener(ec)

        return marker

    }

    fun addAllMarkers(allPoints : ArrayList<MarkerPosition>) {

        for ( i in 0..allPoints.size - 1){
            var marker = Marker(map)
            val imgOriginal = ContextCompat.getDrawable(this, R.drawable.hunter_icon)!!
            val bitmap = createBitmap(imgOriginal.intrinsicWidth, imgOriginal.intrinsicHeight)
            val canvas = Canvas(bitmap)
            imgOriginal.setBounds(0, 0, canvas.width, canvas.height)
            imgOriginal.draw(canvas)
            val resizedBitmap = bitmap.scale(200, 200)
            val resizedDrawable = resizedBitmap.toDrawable(resources)

            marker.icon = resizedDrawable
            marker.position = GeoPoint(allPoints.get(i).lattitude, allPoints.get(i).longitude)
            map.overlays.add(marker)
            map.invalidate()

            marker.setOnMarkerClickListener(ec)
        }

    }

    override fun changerListeOffres(nouvelleListe: ListeOffre) {
        offres = nouvelleListe

        for ( i in 0..offres!!.listsOffres.size - 1){
            var offre = offres!!.listsOffres.values.elementAt(i)
            if ( !offre.accompli){ addMarker(offre.position) }
        }
    }

    override fun changerOffre(id: Int, nouvelleOffre: Offre) {
        TODO("Not yet implemented")
    }

    override fun ajoutOffre(nouvelleOffre: Offre) {
        TODO("Not yet implemented")
    }

    fun requestLocationPermission() {
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST
            )
        } else {
            getUserLocation()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION_REQUEST &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            getUserLocation()
        }
    }

    @SuppressLint("MissingPermission")
    fun getUserLocation() {

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val lat = location.latitude
                val lon = location.longitude

                phoneLocation = GeoPoint(lat, lon)
                map.controller.setCenter(GeoPoint(phoneLocation))
            }
        }
    }

    inner class Ecouteur : Marker.OnMarkerClickListener{
        override fun onMarkerClick(marker: Marker?, mapView: MapView?): Boolean {
            marker?.infoWindow = null

            val dialog = OffreDialog(this@MapActivity)
            dialog.show()

            return true
        }



    }


}