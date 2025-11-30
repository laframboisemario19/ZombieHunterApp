package com.example.zombie_app

class Chasseur (
    id : Int,
    prenom : String,
    nom : String,
    position: MarkerPosition,
    nomUsager : String,
    motDePasse : String,
    photo : String,
    dateCreationCompte : String,
    dateNaissance : String,
    phrasePerso : String,
    val nb_pas : Int,
    val nb_zombie_tue : Int,
    val cote : Int) : Utilisateur(id,
    prenom,
    nom,
    position,
    nomUsager,
    motDePasse,
    photo,
    dateCreationCompte,
    dateNaissance,
    phrasePerso) {
}