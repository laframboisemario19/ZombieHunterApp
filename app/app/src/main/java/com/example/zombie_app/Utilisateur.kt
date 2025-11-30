package com.example.zombie_app

import java.io.Serializable

open class Utilisateur (
    val id : Int,
    val nom : String,
    val position: MarkerPosition,
    val nomUsager : String,
    val motDePasse : String,
    val nb_pas : Int,
    val nb_zombie_tue : Int,
    val cote : Int,
    val photo : String,
    val dateNaissance : String,
    val phrasePerso : String
    ) : Serializable{

}