package com.example.zombie_app

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley

object Modele : Sujet {
    var valeur : ListeOffre? = null
    lateinit var listeOffreAdapter : ArrayList<HashMap<String,Any>>
    var obs : Observateur? = null
    var queue : RequestQueue? = null
    var markerTemp = MarkerPosition(0.0, 0.0)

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

    fun listeOffreToAdapter(liste: ListeOffre?): ArrayList<HashMap<String, Any>> {
        val data = ArrayList<HashMap<String, Any>>()
        if (liste == null) return data

        liste.listsOffres.forEach { offre ->
            val hm = HashMap<String, Any>()

            //"2025-11-29 18:38:50..." -> "2025-11-29"
            val dateAff = offre.date.substringBefore(" ") ?: ""

            val nb = offre.nbZombies ?: 0
            val nbAff = if (nb <= 1) "$nb Zombie" else "$nb Zombies"

            val accompliAff = if (offre.accompli) "Accompli" else "À faire"
            val descAff = offre.description ?: ""


            // 7) position -> formatage nombre avec 5 décimales
            val lat = offre.position.lattitude ?: 0.0
            val lon = offre.position.longitude ?: 0.0
            val latAff = String.format("%.5f", lat)
            val lonAff = String.format("%.5f", lon)

            // Remplir la HashMap avec les clés que tu utilises dans from = arrayOf(...)
            hm["accompli"] = accompliAff
            hm["date"] = dateAff
            hm["nbZombies"] = nbAff
            hm["description"] = descAff
            hm["recompense"] = offre.recompense
            // attention : tu utilises "lattitude" dans ton mapping, je conserve pour compatibilité
            hm["lattitude"] = latAff
            hm["longitude"] = lonAff
            hm["photo"] = offre.photo

            data.add(hm)
        }
        return data
    }

    override fun addObs(o: Observateur) {
        this.obs = o
    }

    override fun removeObs(o: Observateur) {
        this.obs = null
    }

    override fun avertirObservateurs(valeur : ListeOffre) {
        listeOffreAdapter = listeOffreToAdapter(valeur)
        obs!!.changement(valeur)
    }

}