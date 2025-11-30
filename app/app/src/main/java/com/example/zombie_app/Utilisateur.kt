package com.example.zombie_app

import java.io.Serializable

open class Utilisateur (
    val id : Int,
    val prenom : String,
    val nom : String,
    val position: MarkerPosition,
    val nomUsager : String,
    val motDePasse : String,
    val photo : String,
    val dateCreationCompte : String,
    val dateNaissance : String,
    val phrasePerso : String
    ) : Serializable{

}