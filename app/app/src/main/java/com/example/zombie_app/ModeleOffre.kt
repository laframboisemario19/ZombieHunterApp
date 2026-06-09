package com.example.zombie_app

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import org.json.JSONArray
import java.time.LocalDateTime

object ModeleOffre : SujetOffre {
    var valeur: ListeOffre? = null
    lateinit var listeOffreAdapter: ArrayList<HashMap<String, Any>>
    private val observateurs: ArrayList<ObservateurOffres> = ArrayList()
    var fusedLocationClient: FusedLocationProviderClient? = null
    var markerTemp = MarkerPosition(0.0, 0.0)
    var offreIdTemp = 0

    fun initialiser(contexte: Context) {
        try {
            val json = contexte.assets.open("offres.json").bufferedReader().readText()
            val response = JSONArray(json)
            val liste = ListeOffre()
            for (i in 0 until response.length()) {
                val obj = response.getJSONObject(i)
                val offre = Offre(
                    id = obj.getInt("id"),
                    accompli = obj.getString("accompli") == "t",
                    date = obj.getString("date_creation"),
                    nbZombies = obj.getInt("nombre_zombie"),
                    description = obj.getString("description"),
                    photo = obj.getString("photo"),
                    recompense = obj.getString("recompense"),
                    position = MarkerPosition(obj.optDouble("latitude", 0.0), obj.optDouble("longitude", 0.0))
                )
                liste.listsOffres.put(offre.id, offre)
            }
            updateValeur(liste)
        } catch (e: Exception) {
            Log.e("OFFRE_ERROR", "Erreur chargement des offres: ${e.message}")
        }
    }

    fun updateValeur(valeur: ListeOffre) {
        this.valeur = valeur
        avertirObservateurs(valeur)
    }

    fun updateAccompli(id: Int, photoBase64: String) {
        val offre = valeur?.listsOffres?.get(id) ?: return
        offre.accompli = true
        offre.photo = photoBase64
        valeur?.let { updateValeur(it) }
    }

    fun listeOffreToAdapter(liste: ListeOffre?): ArrayList<HashMap<String, Any>> {
        val data = ArrayList<HashMap<String, Any>>()
        if (liste == null) return data

        liste.listsOffres.values.sortedWith(compareBy { it.accompli }).forEach { offre ->
            val nb = offre.nbZombies
            val hm = HashMap<String, Any>()
            hm["id"] = offre.id
            hm["accompli"] = if (offre.accompli) "Accompli" else "À faire"
            hm["date"] = offre.date.substringBefore(" ")
            hm["nbZombies"] = if (nb <= 1) "$nb Zombie" else "$nb Zombies"
            hm["description"] = offre.description
            hm["recompense"] = offre.recompense
            hm["lattitude"] = String.format("%.5f", offre.position.lattitude)
            hm["longitude"] = String.format("%.5f", offre.position.longitude)
            hm["photo"] = offre.photo
            data.add(hm)
        }
        return data
    }

    override fun addObsOffre(o: ObservateurOffres) {
        if (!observateurs.contains(o)) observateurs.add(o)
    }

    override fun removeObsOffre(o: ObservateurOffres) {
        observateurs.remove(o)
    }

    override fun avertirObservateurs(valeur: ListeOffre) {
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
        val client = fusedLocationClient ?: run {
            Log.e("LOCATION_ERROR", "FusedLocationProviderClient non initialisé dans ModeleOffre.")
            return
        }

        client.lastLocation.addOnSuccessListener { location ->
            if (location == null) {
                Log.e("LOCATION_ERROR", "Impossible d'obtenir la position. Offre non créée.")
                return@addOnSuccessListener
            }
            val nouvelId = (valeur?.listsOffres?.keys?.maxOrNull() ?: 0) + 1
            ajouterOffre(Offre(
                id = nouvelId,
                accompli = false,
                date = LocalDateTime.now().toString(),
                nbZombies = 5,
                description = "AIDE! Urgence déclenchée par secousse du téléphone.",
                photo = "",
                recompense = "200 Z-Coins",
                position = MarkerPosition(location.latitude, location.longitude)
            ))
        }.addOnFailureListener {
            Log.e("LOCATION_ERROR", "Erreur lors de la récupération de la position: ${it.message}")
        }
    }
}
