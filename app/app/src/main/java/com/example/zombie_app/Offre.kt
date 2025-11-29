package com.example.zombie_app

import java.io.Serializable

class Offre(var accompli: Boolean,
            var date: String,
            var nbZombies: String,
            var description: String,
            var photo :String,
            var recompense: String,
            var longitude: String,
            var latitude: String ) : Serializable{
}