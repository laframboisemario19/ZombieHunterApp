package com.example.zombie_app

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley

object ModeleOffre : SujetOffre {
    var valeur : ListeOffre? = null
    lateinit var listeOffreAdapter : ArrayList<HashMap<String,Any>>
    var obs : ObservateurOffres? = null
    var queue : RequestQueue? = null
    var markerTemp = MarkerPosition(0.0, 0.0)
    var offreIdTemp = 0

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
                        id = obj.getInt("id"),
                        accompli = obj.getString("accompli") == "t", // true if "t"
                        date = obj.getString("date_creation"),
                        nbZombies = obj.getInt("nombre_zombie"),
                        description = obj.getString("description"),
                        photo = obj.getString("photo"),
                        recompense = obj.getString("recompense"),
                        position = MarkerPosition(obj.getDouble("latitude"),obj.getDouble("longitude")),
                    )
                    liste.listsOffres.put(offre.id, offre)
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

        liste.listsOffres.values.forEach { offre ->
            val hm = HashMap<String, Any>()

            //"2025-11-29 18:38:50..." -> "2025-11-29"
            val dateAff = offre.date.substringBefore(" ") ?: ""
            val nb = offre.nbZombies ?: 0
            val nbAff = if (nb <= 1) "$nb Zombie" else "$nb Zombies"
            val accompliAff = if (offre.accompli) "Accompli" else "À faire"
            val latAff = String.format("%.5f", offre.position.lattitude)
            val lonAff = String.format("%.5f", offre.position.longitude)

            hm["accompli"] = accompliAff
            hm["date"] = dateAff
            hm["nbZombies"] = nbAff
            hm["description"] = offre.description
            hm["recompense"] = offre.recompense
            hm["lattitude"] = latAff
            hm["longitude"] = lonAff
            hm["photo"] = offre.photo
            data.add(hm)
        }
        return data
    }

    override fun addObsOffre(o: ObservateurOffres) {
        this.obs = o
    }

    override fun removeObsOffre(o: ObservateurOffres) {
        this.obs = null
    }

    override fun avertirObservateurs(valeur : ListeOffre) {
        listeOffreAdapter = listeOffreToAdapter(valeur)
        obs?.changerListeOffres(valeur)
    }

}