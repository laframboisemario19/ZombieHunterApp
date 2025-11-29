package com.example.zombie_app

import android.graphics.Canvas
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import androidx.core.graphics.scale
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import java.io.File
import org.osmdroid.views.overlay.Marker
import com.example.zombie_app.OffreDialog

class MapActivity : AppCompatActivity() {

    lateinit var map : MapView
    var markerList = ArrayList<Marker>()
    var ec = Ecouteur()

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

        val posTest = MarkerPosition(45.5017, -73.5673)
        addMarker(posTest)

    }

    fun addMarker(position : MarkerPosition) {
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

        markerList.add(marker)
        marker.setOnMarkerClickListener(ec)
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

            markerList.add(marker)
            marker.setOnMarkerClickListener(ec)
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