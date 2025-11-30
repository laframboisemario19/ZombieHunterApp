package com.example.zombie_app

interface ObservateurUtilisateurs {
    fun changerListeUtilisateurs(nouvelleListe: ListeUtilisateur)
    fun changerUtilisateur(id : Int, nouvelleUtilisateur : Utilisateur)
    fun ajoutUtilisateur(nouvelleUtilisateur : Utilisateur)
}