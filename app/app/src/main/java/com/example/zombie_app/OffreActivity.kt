package com.example.zombie_app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide

class OffreActivity : AppCompatActivity() , Observateur {
    lateinit var liste : ListView
    var lanceur: ActivityResultLauncher<Intent>? = null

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
        liste.setOnItemClickListener{ _,view,_,_ ->
            val offreChoisie = view as CardView
            val recomp = offreChoisie.findViewById<TextView>(R.id.offre_recompense).text
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Confirmez que la tâche est accomplie")
            builder.setMessage("Veuillez prendre une photo, une fois confirmé, vous allez recevoir la recompense suivant: ${recomp.toString()}")

            builder.setPositiveButton("Terminé") { dialog, which ->

                Toast.makeText(this, "Cette offre est terminée", Toast.LENGTH_SHORT).show()
            }
            builder.setNegativeButton("Annuler") { dialog, which ->
            }
            val dialog = builder.create()
            dialog.show()
        }

        var v = Modele.listeOffreAdapter
        val adapter = monAdapter(this,
            v,
            R.layout.composante_offre,
            arrayOf("accompli","date", "nbZombies", "description","recompense", "longitude", "lattitude"),
            intArrayOf(R.id.offre_accompli,R.id.offre_date, R.id.nombre_zombies ,
                R.id.offre_description,R.id.offre_recompense, R.id.offre_longitude, R.id.offre_latitude))
        liste.adapter = adapter
    }

    inner class monAdapter(context :Context,
                           data : ArrayList<HashMap<String,
                                   Any>>, resource: Int, from :Array<String>,
                           to : IntArray): SimpleAdapter(context, data, resource, from, to) {
        override fun setViewImage(v: ImageView, value: String) {
            Glide.with(this@OffreActivity).load(value).into(v)

        }
    }

    override fun onStart() {
        super.onStart()
        Modele.addObs(this)
        //Modele.initialiser(this)
    }

    override fun onStop() {
        super.onStop()
    }

    override fun changement(nouvelleValeur: ListeOffre) {
        var v = Modele.listeOffreAdapter
        val adapter = monAdapter(this,
            v,
            R.layout.composante_offre,
            arrayOf("accompli","date", "nbZombies", "description","recompense", "longitude", "lattitude"),
            intArrayOf(R.id.offre_accompli,R.id.offre_date, R.id.nombre_zombies ,
                R.id.offre_description,R.id.offre_recompense, R.id.offre_longitude, R.id.offre_latitude))
        liste.adapter = adapter
    }
}