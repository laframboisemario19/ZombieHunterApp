package com.example.zombie_app

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

object Modele : Sujet {
    var valeur : ListeOffre? = null
    var obs : Observateur? = null
    var queue : RequestQueue? = null

    fun initialiser(contexte : Context) {
        val url = "http://159.203.33.230/api.php"
        if ( queue == null){
            queue = Volley.newRequestQueue(contexte)
        }
        val jsonArrayRequest = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                val liste = ListeOffre()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)

                    val offre = Offre(
                        accompli = obj.getString("accompli") == "t", // true if "t"
                        date = obj.getString("date_creation"),
                        nbZombies = obj.getInt("nombre_zombie"),
                        description = obj.getString("description"),
                        photo = obj.getString("photo"),
                        recompense = obj.getString("recompense"),
                        position = MarkerPosition(obj.getDouble("latitude"),obj.getDouble("longitude")),
                    )

                    liste.listsOffres?.add(offre)
                }

                updateValeur(liste)
            },
            { error ->
                error.printStackTrace()
            }
        )

        queue?.add(jsonArrayRequest)
    }

    fun updateValeur(valeur : ListeOffre){
        this.valeur = valeur
        avertirObservateurs(valeur)
    }

    override fun addObs(o: Observateur) {
        this.obs = o
    }

    override fun removeObs(o: Observateur) {
        this.obs = null
    }

    override fun avertirObservateurs(valeur : ListeOffre) {
        obs!!.changement(valeur)
    }

}