package com.example.zombie_app

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import org.osmdroid.util.GeoPoint
import kotlin.String
import kotlin.random.Random

object ModeleUtilisateur : SujetUtilisateur{
    var valeur : ListeUtilisateur? = null
    lateinit var listeUtilisateurAdapter : ArrayList<HashMap<String, Any>>
    // 💡 CORRECTION : Remplacer l'observateur unique par une liste
    private val observateurs: ArrayList<ObservateurUtilisateurs> = ArrayList()
    var queue : RequestQueue? = null
    var phonePosition = GeoPoint(45.5017, -73.5673)

    fun initialiser(contexte : Context) {
        val url = "http://159.203.33.230/api_utilisateur.php"
        if ( queue == null) {
            queue = Volley.newRequestQueue(contexte)
        }
        val jsonArrayRequest = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                val liste = ListeUtilisateur()
                for ( i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    var utilisateur : Utilisateur? = null

                    // 💡 CORRECTION : Utiliser optDouble pour sécuriser la lecture de la position
                    val lat = obj.optDouble("latitude", phonePosition.latitude)
                    val lon = obj.optDouble("longitude", phonePosition.longitude)
                    val position = MarkerPosition(lat, lon)

                    if ( obj.getString("est_chasseur").equals("t")){
                        utilisateur = Chasseur(
                            id = obj.getInt("id"),
                            position = position, // Utiliser la position sécurisée
                            nomUsager = obj.getString("nom_utilisateur"),
                            motDePasse = obj.getString("mot_de_passe"),
                            photo = obj.getString("photo"),
                            dateCreationCompte = obj.getString("date_creation"),
                            dateNaissance = obj.getString("date_naissance"),
                            phrasePerso = obj.getString("phrase_perso"),
                            nb_pas = obj.optInt("nombre_pas", 0), // Sécurisation supplémentaire
                            nb_zombie_tue = obj.optInt("nombre_zombie_tue", 0), // Sécurisation supplémentaire
                            cote = Random.nextDouble(2.0,5.0)//obj.optDouble("rating", 4.0) // Sécurisation supplémentaire
                        )
                    }
                    else{
                        utilisateur = Demandeur(
                            id = obj.getInt("id"),
                            position = position, // Utiliser la position sécurisée
                            nomUsager = obj.getString("nom_utilisateur"),
                            motDePasse = obj.getString("mot_de_passe"),
                            photo = obj.getString("photo"),
                            dateCreationCompte = obj.getString("date_creation"),
                            dateNaissance = obj.getString("date_naissance"),
                            phrasePerso = obj.getString("phrase_perso")
                        )
                    }
                    liste.listsUtilisateur.put(utilisateur.id, utilisateur)
                }
                updateValeur(liste)
            },
            {
                    error ->
                error.printStackTrace()
            }
        )
        queue?.add(jsonArrayRequest)
    }

    fun updateValeur(valeur : ListeUtilisateur){
        this.valeur = valeur
        avertirObservateursUtilisateur(valeur)
    }

    // ... (listeUtilisateurToAdapter reste inchangé) ...
    fun listeUtilisateurToAdapter(liste: ListeUtilisateur?): ArrayList<HashMap<String, Any>> {
        val data = ArrayList<HashMap<String, Any>>()
        if (liste == null) return data

        liste.listsUtilisateur.values.forEach { utilisateur ->
            if ( utilisateur is Chasseur ) {
                val hm = HashMap<String, Any>()

                //"2025-11-29 18:38:50..." -> "2025-11-29"
                val lattitude = utilisateur.position.lattitude.toString()
                val longitude = utilisateur.position.longitude.toString()
                val nb_pas = "nombre de pas : " + utilisateur.nb_pas.toString()
                val nb_zombie_tue =
                    "zombies tués : " + utilisateur.nb_zombie_tue.toString()

                hm["nomUsage"] = utilisateur.nomUsager
                hm["lattitude"] = lattitude
                hm["longitude"] = longitude
                if(nb_zombie_tue.toInt() % 2 == 0){
                    hm["photo"] = R.drawable.chasseur_image.toString()
                }else{
                    hm["photo"] = R.drawable.female_chasseur.toString()
                }
                hm["phrase_perso"] = utilisateur.phrasePerso
                hm["nb_pas"] = nb_pas
                hm["nb_zombie_tue"] = nb_zombie_tue
                hm["cote"] = utilisateur.cote

                data.add(hm)
            }
        }
        return data
    }


    override fun addObsUtilisateur(o: ObservateurUtilisateurs) {
        if (!observateurs.contains(o)) {
            observateurs.add(o)
        }
    }

    override fun removeObsUtilisateur(o: ObservateurUtilisateurs) {
        observateurs.remove(o)
    }

    override fun avertirObservateursUtilisateur(valeur: ListeUtilisateur) {
        listeUtilisateurAdapter = listeUtilisateurToAdapter(valeur)
        // 💡 CORRECTION : Avertir TOUS les observateurs
        observateurs.forEach { it.changerListeUtilisateurs(valeur) }
    }
}