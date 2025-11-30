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

    // Propriétés de l'interface utilisateur et des données
    private lateinit var map: MapView
    private lateinit var demandeButton: Button
    private lateinit var voirDemandes: Button
    private lateinit var voirChasseurs: Button
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // OPTIMISATION : Icône de marqueur créée une seule fois
    private lateinit var demandeMarkerIcon: Drawable

    // Données et état
    private var hmMarker = HashMap<Marker, Int>()
    private var aideEnable = false
    private var phoneLocation = GeoPoint(45.5017, -73.5673)

    // Écouteur pour les marqueurs
    private val markerClickListener = MarkerClickListener()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupOsmDroidConfig()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        requestLocationPermission()

        setContentView(R.layout.activity_map)

        initializeViews()
        setupMapController()

        // OPTIMISATION CLÉ : Pré-calculer l'icône coûteuse une seule fois
        prepareMarkerIcon()

        setupListeners() // Doit être appelé après prepareMarkerIcon
    }

    // --- Initialisation et configuration ---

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
        // Initialiser l'état visuel du bouton au démarrage
        updateDemandeButtonState()
    }

    private fun setupMapController() {
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.controller.apply {
            setZoom(15.0)
            setCenter(phoneLocation)
        }
    }

    /**
     * Crée et stocke l'icône redimensionnée une seule fois pour améliorer la performance.
     */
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
            // Activer le mode
            aideEnable = true

            // FEEDBACK VISUEL : Mettre à jour l'apparence du bouton
            updateDemandeButtonState()

            // FEEDBACK VISUEL : Afficher un message d'instruction
            Toast.makeText(this, "Cliquez sur la carte pour placer la demande d'aide !", Toast.LENGTH_LONG).show()
        }

        voirDemandes.setOnClickListener {
            val intent = Intent(this, OffreActivity::class.java)
            startActivity(intent)
        }

        voirChasseurs.setOnClickListener {
            val intent = Intent(this, ChasseurActivity::class.java)
            startActivity(intent)
        }

        // Gestion du clic sur la carte (pour créer une nouvelle offre)
        map.overlays.add(object : org.osmdroid.views.overlay.Overlay() {
            override fun onSingleTapConfirmed(e: android.view.MotionEvent, mapView: MapView): Boolean {
                if (aideEnable) {
                    val geoPoint = mapView.projection.fromPixels(e.x.toInt(), e.y.toInt())
                    ModeleOffre.markerTemp = MarkerPosition(geoPoint.latitude, geoPoint.longitude)
                    aideEnable = false

                    // FEEDBACK VISUEL : Réinitialiser le style du bouton après l'action
                    updateDemandeButtonState()

                    val intent = Intent(this@MapActivity, CreeOffreActivity::class.java)
                    startActivity(intent)
                    return true
                }
                return false
            }
        })
    }

    /**
     * Gère l'apparence du bouton pour indiquer si le mode de placement est actif.
     */
    private fun updateDemandeButtonState() {
        if (!aideEnable) {
            // Mode ACTIF : Utiliser une couleur d'erreur/alerte
            demandeButton.setBackgroundColor(Color.rgb(139, 0, 0))
            demandeButton.setTextColor(Color.WHITE)
            demandeButton.text = "PLACEMENT ACTIF"
        } else {
            // Mode INACTIF : Utiliser la couleur primaire par défaut
            demandeButton.setBackgroundColor(Color.DKGRAY)
            demandeButton.setTextColor(Color.WHITE)
            demandeButton.text = "DEMANDER DE L'AIDE"
        }
    }

    // --- Gestion de la localisation ---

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

    // --- Gestion des marqueurs ---

    private fun addMarker(position: MarkerPosition): Marker {
        val marker = Marker(map)

        // Utiliser l'icône précalculée (performant)
        marker.icon = demandeMarkerIcon
        marker.position = GeoPoint(position.lattitude, position.longitude)
        marker.setOnMarkerClickListener(markerClickListener)

        map.overlays.add(marker)
        return marker
    }

    // --- Cycle de vie et Observateur ---

    override fun onResume() {
        super.onResume()
        ModeleOffre.addObsOffre(this)

        ModeleOffre.valeur?.let { changerListeOffres(it) }
        ModeleOffre.initialiser(applicationContext)

        map.onResume() // Pour osmdroid
    }

    override fun onPause() {
        super.onPause()
        ModeleOffre.removeObsOffre(this)

        map.onPause() // Pour osmdroid
    }

    override fun changerListeOffres(nouvelleListe: ListeOffre) {
        runOnUiThread {
            // 1) Retirer les anciens markers
            hmMarker.keys.toList().forEach { m ->
                map.overlays.remove(m)
            }
            hmMarker.clear()

            // 2) Ajouter les nouveaux markers
            nouvelleListe.listsOffres.values.forEach { offre ->
                if (!offre.accompli) {
                    val marker = addMarker(offre.position)
                    hmMarker[marker] = offre.id
                }
            }

            // 3) Forcer le redraw
            map.invalidate()
        }
    }

    // Implémentations obligatoires (non utilisées ici)
    override fun changerOffre(id: Int, nouvelleOffre: Offre) {}
    override fun ajoutOffre(nouvelleOffre: Offre) {
        runOnUiThread {
            if (!nouvelleOffre.accompli) {
                val marker = addMarker(nouvelleOffre.position)
                hmMarker[marker] = nouvelleOffre.id
            }
            map.invalidate() // Forcer le rafraîchissement

            // OPTIONNEL : Centrer la carte sur la nouvelle offre
            map.controller.animateTo(GeoPoint(nouvelleOffre.position.lattitude, nouvelleOffre.position.longitude))
        }
    }

    // --- Classe Interne pour le Clic de Marqueur ---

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