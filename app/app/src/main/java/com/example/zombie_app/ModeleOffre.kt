package com.example.zombie_app

import android.content.Context
import android.util.Log
import com.android.volley.AuthFailureError
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONException
import org.json.JSONObject

object ModeleOffre : SujetOffre {
    var valeur : ListeOffre? = null
    lateinit var listeOffreAdapter : ArrayList<HashMap<String,Any>>
    private val observateurs: ArrayList<ObservateurOffres> = ArrayList()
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

                    val lat = obj.optDouble("latitude", 0.0)
                    val lon = obj.optDouble("longitude", 0.0)

                    val offre = Offre(
                        id = obj.getInt("id"),
                        accompli = obj.getString("accompli") == "t", // true if "t"
                        date = obj.getString("date_creation"),
                        nbZombies = obj.getInt("nombre_zombie"),
                        description = obj.getString("description"),
                        photo = obj.getString("photo"),
                        recompense = obj.getString("recompense"),
                        position = MarkerPosition(lat, lon),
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

    fun updateAccompli(id : Int, photoBase64: String) { // 💡 Retirer le Context, utiliser ModeleOffre.queue

        val url = "http://159.203.33.230/api.php"

        val putData = JSONObject().apply {
            try {
                put("id", id)
                put("accompli", true)
            } catch (e: JSONException) {
                e.printStackTrace()
            }
        }

        val putRequest = object : JsonObjectRequest(
            Method.PUT,
            url,
            putData,
            Response.Listener { response ->
                // Succès de la mise à jour API
                Log.d("PUT_SUCCESS", response.toString())

                // 💡 CORRECTION CRITIQUE : Mettre à jour et notifier le modèle ICI
                val offreAModifier = valeur?.listsOffres?.get(id)
                if (offreAModifier != null) {
                    offreAModifier.accompli = true
                    valeur?.let { updateValeur(it) } // Notifier les observateurs (carte, liste)
                }
            },
            Response.ErrorListener { error ->
                // Erreur API
                Log.e("PUT_ERROR", error.toString())
            }
        ) {
            @Throws(AuthFailureError::class)
            override fun getHeaders(): Map<String, String> {
                val headers: MutableMap<String, String> = HashMap()
                headers["Content-Type"] = "application/json; charset=utf-8"
                return headers
            }
        }

        // 💡 Utiliser la queue du modèle et non Volley.newRequestQueue
        queue?.add(putRequest)
    }

    fun listeOffreToAdapter(liste: ListeOffre?): ArrayList<HashMap<String, Any>> {
        val data = ArrayList<HashMap<String, Any>>()
        if (liste == null) return data

        // 💡 Tri : Trier par la propriété 'accompli'.
        // 'false' (À faire) vient avant 'true' (Accompli).
        val offresTriees = liste.listsOffres.values.sortedWith(
            compareBy { it.accompli }
        )

        offresTriees.forEach { offre ->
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
        if (!observateurs.contains(o)) {
            observateurs.add(o)
        }
    }

    override fun removeObsOffre(o: ObservateurOffres) {
        observateurs.remove(o)
    }

    override fun avertirObservateurs(valeur : ListeOffre) {
        listeOffreAdapter = listeOffreToAdapter(valeur)
        observateurs.forEach { it.changerListeOffres(valeur) }
    }

    fun ajouterOffre(nouvelleOffre: Offre) {
        if (valeur == null) return

        valeur!!.listsOffres[nouvelleOffre.id] = nouvelleOffre

        // Notifier les observateurs qu'un seul élément a été ajouté
        avertirObservateursAjout(nouvelleOffre)
    }

    // 💡 NOUVELLE FONCTION : Avertir UN SEUL ajout, pas toute la liste
    override fun avertirObservateursAjout(nouvelleOffre: Offre) {
        listeOffreAdapter = listeOffreToAdapter(valeur) // Mise à jour de la liste d'adaptateur complète
        observateurs.forEach { it.ajoutOffre(nouvelleOffre) }
    }

}