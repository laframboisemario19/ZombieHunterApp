package com.example.zombie_app

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import androidx.annotation.NonNull
import com.bumptech.glide.Glide
import com.example.zombie_app.OffreActivity

class OffreDialog(@NonNull val parent : MapActivity) : Dialog(parent) {
    lateinit var btnFermer : Button
    lateinit var btnTue : Button
    lateinit var root : View



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.pop_offre)

        btnFermer = findViewById(R.id.fermerButton)
        btnTue = findViewById(R.id.tuerButton)

        root = findViewById<View>(R.id.composante_offre_layout)
        val txtDescription = root.findViewById<TextView>(R.id.offre_description)
        val offreAccompli = root.findViewById<TextView>(R.id.offre_accompli)
        val offreDate = root.findViewById<TextView>(R.id.offre_date)
        val nombreZombies = root.findViewById<TextView>(R.id.nombre_zombies)
        val txtRecompense = root.findViewById<TextView>(R.id.offre_recompense)
        val txtLongitude = root.findViewById<TextView>(R.id.offre_longitude)
        val txtLatitude = root.findViewById<TextView>(R.id.offre_latitude)

        val eod = EcoueteurOffreDialog()

        btnTue.setOnClickListener(eod)
        btnFermer.setOnClickListener(eod)

        val offreId = ModeleOffre.offreIdTemp
        val offre = ModeleOffre.valeur?.listsOffres?.get(offreId)

        txtDescription.text = offre?.description
        offreAccompli.text = if (offre!!.accompli) "Accompli" else "À faire"
        offreDate.text = offre?.date?.substringBefore(" ") ?: ""
        nombreZombies.text = offre?.nbZombies.toString()
        txtRecompense.text = offre?.recompense
        txtLongitude.text = String.format("%.5f", offre.position.longitude)
        txtLatitude.text = String.format("%.5f", offre.position.lattitude)


    }

    inner class EcoueteurOffreDialog : View.OnClickListener {
        override fun onClick(v: View?) {
            if (v == btnTue) {

                dismiss()
            }
            else {
                dismiss()
            }
        }

    }
}