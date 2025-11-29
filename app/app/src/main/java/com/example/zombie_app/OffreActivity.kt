package com.example.zombie_app

import android.content.Context
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide

class OffreActivity : AppCompatActivity() , Observateur {
    lateinit var liste : ListView
    var listeOffre :ListeOffre? = null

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
            val offreChoisie = view as LinearLayout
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
    }

    inner class monAdapter(context :Context, data : List<Map<String, Any>>, resource: Int, from :Array<String>, to : IntArray): SimpleAdapter(context, data, resource, from, to) {
        override fun setViewImage(v: ImageView, value: String) {
            Glide.with(this@OffreActivity).load(value).into(v)

        }
    }
    override fun onStart() {
        super.onStart()
        Modele.initialiser(this)
    }

    override fun onStop() {
        super.onStop()
    }

    // On doit modifier pour accepter le klaxon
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

    override fun changement(nouvelleValeur: ListeOffre) {
        listeOffre = nouvelleValeur
        val adapter = monAdapter(this,
            listeOffre,
            R.layout.composante_offre,
            arrayOf("accompli","date", "nbZombies", "description","recompense", "longitude", "lattitude"),
            intArrayOf(R.id.offre_accompli,R.id.offre_date, R.id.nombre_zombies ,R.id.offre_description,R.id.offre_recompense, R.id.offre_longitude, R.id.offre_latitude))
        liste.adapter = adapter
    }
}