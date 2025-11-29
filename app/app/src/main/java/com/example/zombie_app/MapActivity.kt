package com.example.zombie_app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import java.io.File
import org.osmdroid.views.overlay.Marker

lateinit var map : MapView

class MapActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Fix Android 11+
        Configuration.getInstance().userAgentValue = packageName
        Configuration.getInstance().osmdroidBasePath = File(cacheDir, "osmdroid")
        Configuration.getInstance().osmdroidTileCache = File(cacheDir, "osmdroid/tiles")

        // Charger la config
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))

        setContentView(R.layout.activity_map)

        map = findViewById<MapView>(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)

        val controller = map.controller
        controller.setZoom(15.0)
        controller.setCenter(GeoPoint(45.5017, -73.5673)) // Montréal


    }

    fun addMarker(position : MarkerPosition) {
        var marker = Marker(map)

        marker.position = GeoPoint(position.lattitude, position.longitude)

        // marker.icon = ContextCompat.getDrawable(this, R.drawable.ic_launcher_foreground)
        map.overlays.add(marker)
        map.invalidate()
    }

    fun addAllMarkers(allPoints : ArrayList<MarkerPosition>) {

        for ( i in 0..allPoints.size - 1){
            var marker = Marker(map)
            marker.position = GeoPoint(allPoints.get(i).lattitude, allPoints.get(i).longitude)
            // marker.icon = ContextCompat.getDrawable(this, R.drawable.ic_launcher_foreground)
            map.overlays.add(marker)
            map.invalidate()
        }

    }


}