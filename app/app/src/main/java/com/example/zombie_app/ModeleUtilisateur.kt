package com.example.zombie_app

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import org.osmdroid.util.GeoPoint
import kotlin.String

object ModeleUtilisateur : SujetUtilisateur{
    var valeur : ListeUtilisateur? = null
    lateinit var listeUtilisateurAdapter : ArrayList<HashMap<String, Any>>
    private val observateurs: ArrayList<ObservateurUtilisateurs> = ArrayList()
    private var isQueueInitialized = false // 💡 Ajout d'un drapeau pour la queue
    var queue : RequestQueue? = null
    var phonePosition = GeoPoint(45.5017, -73.5673)

    fun initialiser(contexte : Context) {
        val url = "http://159.203.33.230/api_utilisateur.php"

        // 💡 OPTIMISATION : Assurer l'initialisation unique de la queue
        if (!isQueueInitialized) {
            queue = Volley.newRequestQueue(contexte)
            isQueueInitialized = true
        }

        val jsonArrayRequest = JsonArrayRequest(
            Request.Method.GET, url, null,
            { response ->
                val liste = ListeUtilisateur()
                for ( i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)

                    // Lecture sécurisée des positions
                    val lat = obj.optDouble("latitude", phonePosition.latitude)
                    val lon = obj.optDouble("longitude", phonePosition.longitude)
                    val position = MarkerPosition(lat, lon)

                    val isChasseur = obj.getString("est_chasseur").equals("t")

                    val utilisateur = if (isChasseur){
                        Chasseur(
                            id = obj.getInt("id"),
                            position = position,
                            nomUsager = obj.getString("nom_utilisateur"),
                            motDePasse = obj.getString("mot_de_passe"),
                            photo = obj.getString("photo"),
                            dateCreationCompte = obj.getString("date_creation"),
                            dateNaissance = obj.getString("date_naissance"),
                            phrasePerso = obj.getString("phrase_perso"),
                            nb_pas = obj.optInt("nombre_pas", 0),
                            nb_zombie_tue = obj.optInt("nombre_zombie_tue", 0),
                            cote = obj.optDouble("rating", 5.0)
                        )
                    } else {
                        Demandeur(
                            id = obj.getInt("id"),
                            position = position,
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
            { error ->
                error.printStackTrace()
            }
        )
        queue?.add(jsonArrayRequest)
    }

    fun updateValeur(valeur : ListeUtilisateur){
        this.valeur = valeur
        avertirObservateursUtilisateur(valeur)
    }

    fun listeUtilisateurToAdapter(liste: ListeUtilisateur?): ArrayList<HashMap<String, Any>> {
        val data = ArrayList<HashMap<String, Any>>()
        if (liste == null) return data

        liste.listsUtilisateur.values.forEach { utilisateur ->
            if ( utilisateur is Chasseur ) {
                val hm = HashMap<String, Any>()

                val lattitude = utilisateur.position.lattitude.toString()
                val longitude = utilisateur.position.longitude.toString()
                val nb_pas = "nombre de pas : " + utilisateur.nb_pas.toString()
                val nb_zombie_tue = "zombies tués : " + utilisateur.nb_zombie_tue.toString()

                hm["nomUsage"] = utilisateur.nomUsager
                hm["lattitude"] = lattitude
                hm["longitude"] = longitude
                hm["photo"] = utilisateur.photo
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
        observateurs.forEach { it.changerListeUtilisateurs(valeur) }
    }
}