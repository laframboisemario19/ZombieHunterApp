package com.example.zombie_app

interface Sujet {
    fun addObs(o:Observateur)
    fun removeObs(o:Observateur)
    fun avertirObservateurs(valeur : ListeOffre)
}