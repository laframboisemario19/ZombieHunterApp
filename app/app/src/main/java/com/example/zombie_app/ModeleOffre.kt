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
import java.time.LocalDateTime
import android.annotation.SuppressLint
import com.google.android.gms.location.FusedLocationProviderClient

object ModeleOffre : SujetOffre {
    var valeur : ListeOffre? = null
    lateinit var listeOffreAdapter : ArrayList<HashMap<String,Any>>
    private val observateurs: ArrayList<ObservateurOffres> = ArrayList()
    var fusedLocationClient: FusedLocationProviderClient? = null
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
                        accompli = obj.getString("accompli") == "t",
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

    fun updateAccompli(id : Int, photoBase64: String) {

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
            Method.POST,
            url,
            putData,
            Response.Listener { response ->
                Log.d("PUT_SUCCESS", "Offre $id mise à jour avec succès : $response")

                val offreAModifier = valeur?.listsOffres?.get(id)
                if (offreAModifier != null) {
                    offreAModifier.accompli = true

                    valeur?.let { updateValeur(it) }
                }
            },
            Response.ErrorListener { error ->
                Log.e("PUT_ERROR", "Erreur PUT pour l'offre $id: ${error.message}")
                val errorBody = error.networkResponse?.data?.let { String(it) } ?: "Aucune donnée de réponse."
                Log.e("PUT_ERROR_DETAILS", errorBody)
            }
        ) {
            @Throws(AuthFailureError::class)
            override fun getHeaders(): Map<String, String> {
                val headers: MutableMap<String, String> = HashMap()
                headers["Content-Type"] = "application/json; charset=utf-8"
                return headers
            }
        }
        queue?.add(putRequest)
    }

    fun listeOffreToAdapter(liste: ListeOffre?): ArrayList<HashMap<String, Any>> {
        val data = ArrayList<HashMap<String, Any>>()
        if (liste == null) return data

        val offresTrieesLocales = liste.listsOffres.values.sortedWith(
            compareBy { it.accompli }
        )

        offresTrieesLocales.forEach { offre ->
            val hm = HashMap<String, Any>()

            val dateAff = offre.date.substringBefore(" ") ?: ""
            val nb = offre.nbZombies ?: 0
            val nbAff = if (nb <= 1) "$nb Zombie" else "$nb Zombies"
            val accompliAff = if (offre.accompli) "Accompli" else "À faire"
            val latAff = String.format("%.5f", offre.position.lattitude)
            val lonAff = String.format("%.5f", offre.position.longitude)

            hm["id"] = offre.id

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

        avertirObservateursAjout(nouvelleOffre)
    }

    override fun avertirObservateursAjout(nouvelleOffre: Offre) {
        listeOffreAdapter = listeOffreToAdapter(valeur)
        observateurs.forEach { it.ajoutOffre(nouvelleOffre) }
    }

    @SuppressLint("MissingPermission")
    fun creerOffreUrgence(contexte: Context) {
        val client = fusedLocationClient
        if (client == null) {
            Log.e("LOCATION_ERROR", "FusedLocationProviderClient non initialisé dans ModeleOffre.")
            return
        }

        client.lastLocation.addOnSuccessListener { location ->
            if (location == null) {
                Log.e("LOCATION_ERROR", "Impossible d'obtenir la position. Offre non créée.")
                return@addOnSuccessListener
            }

            val dateCreation = LocalDateTime.now().toString()
            val descriptionUrgence = "AIDE! Urgence déclenchée par secousse du téléphone."
            val recompenseUrgence = "200 Z-Coins"
            val nbZombies = 5

            val jsonObject = JSONObject().apply {
                put("date_creation", dateCreation)
                put("description", descriptionUrgence)
                put("longitude", location.longitude) // 💡 POSITION RÉELLE DU TÉLÉPHONE
                put("latitude", location.latitude)   // 💡 POSITION RÉELLE DU TÉLÉPHONE
                put("recompense", recompenseUrgence)
                put("nombre_zombie", nbZombies)
                put("accompli", "f")
                put("photo", JSONObject.NULL)
            }

            val url = "http://159.203.33.230/api.php"
            val queueToUse = queue ?: Volley.newRequestQueue(contexte)

            val jsonRequest = JsonObjectRequest(
                Request.Method.POST, url, jsonObject,
                { response ->
                    Log.d("VOLLEY_URGENCE", "Offre d'urgence créée: $response")

                    try {
                        val id = response.optInt("id", -1)
                        if (id != -1) {
                            val nouvelleOffre = Offre(
                                id = id,
                                accompli = false,
                                date = dateCreation,
                                nbZombies = nbZombies,
                                description = descriptionUrgence,
                                photo = response.optString("photo", ""),
                                recompense = recompenseUrgence,
                                position = MarkerPosition(location.latitude, location.longitude)
                            )
                            ModeleOffre.ajouterOffre(nouvelleOffre)
                        }
                    } catch (e: Exception) {
                        Log.e("MODEL_UPDATE", "Erreur lors de la mise à jour locale de l'offre d'urgence: ${e.message}")
                    }
                },
                { error ->
                    Log.e("VOLLEY_URGENCE", "Erreur lors de la création de l'offre d'urgence: ${error.message}", error)
                }
            )

            queueToUse.add(jsonRequest)

        }.addOnFailureListener {
            Log.e("LOCATION_ERROR", "Erreur lors de la récupération de la position: ${it.message}")
        }
    }

}