package com.example.zombie_app

import android.content.Context
import android.os.Bundle
import android.widget.ImageView
import android.widget.ListView
import android.widget.SimpleAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide

class ChasseurActivity : AppCompatActivity(), ObservateurUtilisateurs  {
    lateinit var liste : ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chasseur)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        liste = findViewById(R.id.chasseur_liste)
        var v = ModeleUtilisateur.listeUtilisateurAdapter
        val adapter = monAdapter(this,
            v,
            R.layout.composante_chasseur,
            arrayOf("nomUsager", "lattitude","longitude", "photo", "phrasePerso","nb_pas",
                "nb_zombie_tue","cote"),
            intArrayOf(R.id.chasseur_username, R.id.chasseur_lattitude,
                R.id.chasseur_longitude,R.id.chasseur_photo, R.id.chasseur_phrase_perso, R.id.chasseur_nb_pas,
                R.id.chasseur_nb_zombies_tues,R.id.chasseur_cote))
        liste.adapter = adapter

    }

    inner class monAdapter(context : Context,
                           data : ArrayList<HashMap<String,
                                   Any>>, resource: Int, from :Array<String>,
                           to : IntArray): SimpleAdapter(context, data, resource, from, to) {

        init {
            // ViewBinder to correctly bind the RatingBar
            viewBinder = SimpleAdapter.ViewBinder { view, data, _ ->
                if (view is android.widget.RatingBar) {
                    val rating = when (data) {
                        is Number -> data.toFloat()
                        is String -> data.toFloatOrNull() ?: 0f
                        else -> 0f
                    }
                    view.rating = rating
                    true
                } else {
                    false // all other views handled normally by SimpleAdapter
                }
            }
        }

        override fun setViewImage(v: ImageView, value: String) {
            Glide.with(this@ChasseurActivity).load(value).into(v)

        }
    }

    override fun onStart() {
        super.onStart()
        ModeleUtilisateur.addObsUtilisateur(this)
        //Modele.initialiser(this)
    }

    override fun onStop() {
        super.onStop()
    }

    override fun changerListeUtilisateurs(nouvelleListe: ListeUtilisateur) {
        var v = ModeleUtilisateur.listeUtilisateurAdapter
        val adapter = monAdapter(this,
            v,
            R.layout.composante_chasseur,
            arrayOf("nomUsage", "lattitude","longitude", "photo", "phrase_perso","nb_pas",
                "nb_zombie_tue","cote"),
            intArrayOf(R.id.chasseur_username, R.id.chasseur_lattitude,
                R.id.chasseur_longitude,R.id.chasseur_photo, R.id.chasseur_phrase_perso, R.id.chasseur_nb_pas,
                R.id.chasseur_nb_zombies_tues,R.id.chasseur_cote))
        liste.adapter = adapter
    }

    override fun changerUtilisateur(id: Int, nouvelleUtilisateur: Utilisateur) {
        TODO("Not yet implemented")
    }

    override fun ajoutUtilisateur(nouvelleUtilisateur: Utilisateur) {
        TODO("Not yet implemented")
    }

}