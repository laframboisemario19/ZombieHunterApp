package com.example.zombie_app

class Demandeur(
    id : Int,
    position: MarkerPosition,
    nomUsager : String,
    motDePasse : String,
    photo : String,
    dateCreationCompte : String,
    dateNaissance : String,
    phrasePerso : String): Utilisateur(id,
    position,
    nomUsager,
    motDePasse,
    photo,
    dateCreationCompte,
    dateNaissance,
    phrasePerso) {
}