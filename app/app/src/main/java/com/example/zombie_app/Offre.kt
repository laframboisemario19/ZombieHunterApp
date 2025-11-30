package com.example.zombie_app

import java.io.Serializable

class Offre(var id: Int,
            var accompli: Boolean,
            var date: String,
            var nbZombies: Int,
            var description: String,
            var photo :String,
            var recompense: String,
            var position : MarkerPosition ) : Serializable{
}