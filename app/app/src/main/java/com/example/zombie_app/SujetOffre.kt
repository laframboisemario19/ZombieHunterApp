package com.example.zombie_app

interface SujetOffre {
    fun addObsOffre(o:ObservateurOffres)
    fun removeObsOffre(o:ObservateurOffres)
    fun avertirObservateurs(valeur : ListeOffre)
    fun avertirObservateursAjout(nouvelleOffre : Offre)
}