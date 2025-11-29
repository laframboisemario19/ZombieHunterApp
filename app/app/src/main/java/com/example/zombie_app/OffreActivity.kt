package com.example.zombie_app

import android.os.Bundle
import android.widget.ListView
import android.widget.SimpleAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class OffreActivity : AppCompatActivity() {
    lateinit var liste : ListView
    var listeOffres = ArrayList<HashMap<String, Any>>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_offre)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        liste = findViewById(R.id.liste_offres)
        listeOffres = remplirListe()
        //création du adapter pour insérer les valeurs d'une offre dans la composante_offre
        val adapter = SimpleAdapter(this,
            listeOffres,
            R.layout.composante_offre,
            arrayOf("accompli","date", "nbZombies", "description","recompense", "longitude", "lattitude"),
            intArrayOf(R.id.offre_accompli,R.id.offre_date, R.id.nombre_zombies ,R.id.offre_description,R.id.offre_recompense, R.id.offre_longitude, R.id.offre_latitude))
        liste.adapter = adapter
    }

    fun remplirListe() : ArrayList<HashMap<String, Any>> {

        var listeDonnees = ArrayList<HashMap<String, Any>>()
        var hm = HashMap<String,Any>()
        var position = MarkerPosition(45.5017, -73.5673)
        hm.put("accompli", false)
        hm.put("date", "02/04/2097")
        hm.put("nbZombies", 3)
        hm.put("description", "Plein de zombies !!!")
        hm.put("recompense", "Bouteille de lait")
        hm.put("longitude", position.longitude)
        hm.put("lattitude", position.lattitude)
        listeDonnees.add(hm)

        hm = HashMap<String,Any>()
        position = MarkerPosition(45.5027, -73.5663)
        hm.put("accompli", false)
        hm.put("date", "03/04/2097")
        hm.put("nbZombies", 1)
        hm.put("description", "Un très méchant zombie...")
        hm.put("recompense", "Une chèvre")
        hm.put("longitude", position.longitude)
        hm.put("lattitude", position.lattitude)
        listeDonnees.add(hm)

        return listeDonnees
    }
}