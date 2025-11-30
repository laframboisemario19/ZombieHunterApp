package com.example.zombie_app

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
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
import org.osmdroid.views.overlay.Marker
import java.io.File

class MapActivity : AppCompatActivity(), ObservateurOffres {

    private val LOCATION_PERMISSION_REQUEST = 1001

    private lateinit var map: MapView
    private lateinit var demandeButton: Button
    private lateinit var voirDemandes: Button
    private lateinit var voirChasseurs: Button
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var demandeMarkerIcon: Drawable

    private var hmMarker = HashMap<Marker, Int>()
    private var aideEnable = false
    private var phoneLocation = GeoPoint(45.5017, -73.5673)

    private val markerClickListener = MarkerClickListener()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupOsmDroidConfig()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        requestLocationPermission()

        ModeleOffre.fusedLocationClient = fusedLocationClient

        setContentView(R.layout.activity_map)

        initializeViews()
        setupMapController()

        prepareMarkerIcon()

        setupListeners()
    }


    private fun setupOsmDroidConfig() {
        Configuration.getInstance().userAgentValue = packageName
        Configuration.getInstance().osmdroidBasePath = File(cacheDir, "osmdroid")
        Configuration.getInstance().osmdroidTileCache = File(cacheDir, "osmdroid/tiles")
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
    }

    private fun initializeViews() {
        map = findViewById(R.id.map)
        demandeButton = findViewById(R.id.demandeButton)    
        voirDemandes = findViewById(R.id.voirDemandeButton)
        voirChasseurs = findViewById(R.id.voirChasseursButton)
        updateDemandeButtonState()
    }

    private fun setupMapController() {
        map.setTileSource(TileSourceFactory.MAPNIK)

        map.setMultiTouchControls(true)
        map.setBuiltInZoomControls(true)
        map.controller.apply {
            setZoom(15.0)
            setCenter(phoneLocation)
        }
    }

    private fun prepareMarkerIcon() {
        val originalDrawable = ContextCompat.getDrawable(this, R.drawable.demandes_img)!!

        val originalBitmap = createBitmap(originalDrawable.intrinsicWidth, originalDrawable.intrinsicHeight)
        val canvas = Canvas(originalBitmap)
        originalDrawable.setBounds(0, 0, canvas.width, canvas.height)
        originalDrawable.draw(canvas)

        val resizedBitmap = originalBitmap.scale(200, 200)

        demandeMarkerIcon = resizedBitmap.toDrawable(resources)
    }

    private fun setupListeners() {
        demandeButton.setOnClickListener {
            aideEnable = true

            updateDemandeButtonState()
        }

        voirDemandes.setOnClickListener {
            val intent = Intent(this, OffreActivity::class.java)
            startActivity(intent)
        }

        voirChasseurs.setOnClickListener {
            val intent = Intent(this, ChasseurActivity::class.java)
            startActivity(intent)
        }

        map.overlays.add(object : org.osmdroid.views.overlay.Overlay() {
            override fun onSingleTapConfirmed(e: android.view.MotionEvent, mapView: MapView): Boolean {
                if (aideEnable) {
                    val geoPoint = mapView.projection.fromPixels(e.x.toInt(), e.y.toInt())
                    ModeleOffre.markerTemp = MarkerPosition(geoPoint.latitude, geoPoint.longitude)
                    aideEnable = false

                    updateDemandeButtonState()

                    val intent = Intent(this@MapActivity, CreeOffreActivity::class.java)
                    startActivity(intent)
                    return true
                }
                return false
            }
        })
    }

    private fun updateDemandeButtonState() {
        if (!aideEnable) {
            demandeButton.setBackgroundColor(Color.rgb(139, 0, 0))
            demandeButton.setTextColor(Color.WHITE)
            demandeButton.text = "AJOUTER"
        } else {
            demandeButton.setBackgroundColor(Color.DKGRAY)
            demandeButton.setTextColor(Color.WHITE)
            demandeButton.text = "PLACER"
        }
    }


    private fun requestLocationPermission() {
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST)
        } else {
            getUserLocation()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getUserLocation()
        }
    }

    @SuppressLint("MissingPermission")
    private fun getUserLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                phoneLocation = GeoPoint(location.latitude, location.longitude)
                map.controller.setCenter(phoneLocation)
            }
        }
    }


    private fun addMarker(position: MarkerPosition): Marker {
        val marker = Marker(map)

        marker.icon = demandeMarkerIcon
        marker.position = GeoPoint(position.lattitude, position.longitude)
        marker.setOnMarkerClickListener(markerClickListener)

        map.overlays.add(marker)
        return marker
    }


    override fun onResume() {
        super.onResume()
        ModeleOffre.addObsOffre(this)

        ModeleOffre.valeur?.let { changerListeOffres(it) }
        ModeleOffre.initialiser(applicationContext)

        val serviceIntent = Intent(this, CapteurService::class.java)
        startService(serviceIntent)

        map.onResume()
    }

    override fun onPause() {
        super.onPause()
        ModeleOffre.removeObsOffre(this)

        map.onPause()
    }

    override fun changerListeOffres(nouvelleListe: ListeOffre) {
        runOnUiThread {
            hmMarker.keys.toList().forEach { m ->
                map.overlays.remove(m)
            }
            hmMarker.clear()

            nouvelleListe.listsOffres.values.forEach { offre ->
                if (!offre.accompli) {
                    val marker = addMarker(offre.position)
                    hmMarker[marker] = offre.id
                }
            }

            map.invalidate()
        }
    }

    override fun changerOffre(id: Int, nouvelleOffre: Offre) {}
    override fun ajoutOffre(nouvelleOffre: Offre) {
        runOnUiThread {
            if (!nouvelleOffre.accompli) {
                val marker = addMarker(nouvelleOffre.position)
                hmMarker[marker] = nouvelleOffre.id
            }
            map.invalidate()

            map.controller.animateTo(GeoPoint(nouvelleOffre.position.lattitude, nouvelleOffre.position.longitude))
        }
    }


    inner class MarkerClickListener : Marker.OnMarkerClickListener {
        override fun onMarkerClick(marker: Marker?, mapView: MapView?): Boolean {
            marker?.infoWindow = null

            val offreId = hmMarker[marker] ?: return false
            ModeleOffre.offreIdTemp = offreId

            val dialog = OffreDialog(this@MapActivity)
            dialog.show()

            return true
        }
    }
}