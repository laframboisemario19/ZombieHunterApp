package com.example.zombie_app

interface SujetUtilisateur {
    fun addObsUtilisateur(o: ObservateurUtilisateurs)
    fun removeObsUtilisateur(o:ObservateurUtilisateurs)
    fun avertirObservateursUtilisateur(valeur : ListeUtilisateur)
}