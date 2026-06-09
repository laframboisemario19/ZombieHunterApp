package com.example.zombie_app

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.osmdroid.util.GeoPoint
import kotlin.random.Random

object ModeleUtilisateur : SujetUtilisateur {
    var valeur: ListeUtilisateur? = null
    lateinit var listeUtilisateurAdapter: ArrayList<HashMap<String, Any>>
    private val observateurs: ArrayList<ObservateurUtilisateurs> = ArrayList()
    var phonePosition = GeoPoint(45.5017, -73.5673)
    var joueurId = 0

    fun initialiser(contexte: Context) {
        try {
            val json = contexte.assets.open("utilisateurs.json").bufferedReader().readText()
            val response = JSONArray(json)
            val liste = ListeUtilisateur()
            for (i in 0 until response.length()) {
                val obj = response.getJSONObject(i)
                val position = MarkerPosition(
                    obj.optDouble("latitude", phonePosition.latitude),
                    obj.optDouble("longitude", phonePosition.longitude)
                )
                val utilisateur: Utilisateur = if (obj.getString("est_chasseur") == "t") {
                    Chasseur(
                        id = obj.getInt("id"),
                        position = position,
                        nomUsager = obj.getString("nom_utilisateur"),
                        motDePasse = obj.getString("mot_de_passe"),
                        photo = R.drawable.chasseur_image.toString(),
                        dateCreationCompte = obj.getString("date_creation"),
                        dateNaissance = obj.getString("date_naissance"),
                        phrasePerso = obj.getString("phrase_perso"),
                        nb_pas = obj.optInt("nombre_pas", 0),
                        nb_zombie_tue = obj.optInt("nombre_zombie_tue", 0),
                        cote = obj.optDouble("cote", Random.nextDouble(2.0, 5.0))
                    )
                } else {
                    Demandeur(
                        id = obj.getInt("id"),
                        position = position,
                        nomUsager = obj.getString("nom_utilisateur"),
                        motDePasse = obj.getString("mot_de_passe"),
                        photo = obj.optString("photo", ""),
                        dateCreationCompte = obj.getString("date_creation"),
                        dateNaissance = obj.getString("date_naissance"),
                        phrasePerso = obj.getString("phrase_perso")
                    )
                }
                liste.listsUtilisateur.put(utilisateur.id, utilisateur)
            }
            updateValeur(liste)
        } catch (e: Exception) {
            Log.e("UTILISATEUR_ERROR", "Erreur chargement des utilisateurs: ${e.message}")
        }
    }

    fun updateValeur(valeur: ListeUtilisateur) {
        this.valeur = valeur
        avertirObservateursUtilisateur(valeur)
    }

    fun listeUtilisateurToAdapter(liste: ListeUtilisateur?): ArrayList<HashMap<String, Any>> {
        val data = ArrayList<HashMap<String, Any>>()
        if (liste == null) return data

        liste.listsUtilisateur.values.forEach { utilisateur ->
            if (utilisateur is Chasseur) {
                val hm = HashMap<String, Any>()
                hm["nomUsage"] = utilisateur.nomUsager
                hm["lattitude"] = utilisateur.position.lattitude.toString()
                hm["longitude"] = utilisateur.position.longitude.toString()
                hm["photo"] = R.drawable.avatar_chasseur
                hm["phrase_perso"] = utilisateur.phrasePerso
                hm["nb_pas"] = "nombre de pas : ${utilisateur.nb_pas}"
                hm["nb_zombie_tue"] = "zombies tués : ${utilisateur.nb_zombie_tue}"
                hm["cote"] = utilisateur.cote
                data.add(hm)
            }
        }
        return data
    }

    override fun addObsUtilisateur(o: ObservateurUtilisateurs) {
        if (!observateurs.contains(o)) observateurs.add(o)
    }

    override fun removeObsUtilisateur(o: ObservateurUtilisateurs) {
        observateurs.remove(o)
    }

    override fun avertirObservateursUtilisateur(valeur: ListeUtilisateur) {
        listeUtilisateurAdapter = listeUtilisateurToAdapter(valeur)
        observateurs.forEach { it.changerListeUtilisateurs(valeur) }
    }
}
