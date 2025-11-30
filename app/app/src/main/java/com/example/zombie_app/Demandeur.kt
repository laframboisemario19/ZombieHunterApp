package com.example.zombie_app

class Demandeur(
    id : Int,
    prenom : String,
    nom : String,
    position: MarkerPosition,
    nomUsager : String,
    motDePasse : String,
    photo : String,
    dateCreationCompte : String,
    dateNaissance : String,
    phrasePerso : String): Utilisateur(id,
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