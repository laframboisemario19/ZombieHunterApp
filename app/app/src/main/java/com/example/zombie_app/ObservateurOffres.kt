package com.example.zombie_app

interface ObservateurOffres {
    fun changerListeOffres(nouvelleListe: ListeOffre)
    fun changerOffre(id : Int, nouvelleOffre : Offre)
    fun ajoutOffre(nouvelleOffre : Offre)

}