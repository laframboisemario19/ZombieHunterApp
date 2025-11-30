package com.example.zombie_app

class Chasseur (
    id : Int,
    position: MarkerPosition,
    nomUsager : String,
    motDePasse : String,
    photo : String,
    dateCreationCompte : String,
    dateNaissance : String,
    phrasePerso : String,
    val nb_pas : Int,
    val nb_zombie_tue : Int,
    val cote : Double) : Utilisateur(id,
    position,
    nomUsager,
    motDePasse,
    photo,
    dateCreationCompte,
    dateNaissance,
    phrasePerso) {
}