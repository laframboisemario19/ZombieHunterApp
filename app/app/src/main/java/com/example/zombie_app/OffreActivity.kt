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
    var listeOffres = ArrayList<Offre>()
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
            arrayOf("id","date","description","recompense"),
            intArrayOf(R.id.offre_accompli,R.id.offre_date,R.id.offre_description,R.id.offre_recompense))
        liste.adapter = adapter
    }

    fun remplirListe() : ArrayList<Offre> {
        var temp = ArrayList<Offre>()

        return temp
    }
}