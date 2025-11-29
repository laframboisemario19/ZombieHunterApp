package com.example.zombie_app

import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.annotation.NonNull

class OffreDialog(@NonNull val parent : MapActivity) : Dialog(parent) {
    lateinit var btnFermer : Button
    lateinit var btnTue : Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.pop_offre)

        btnFermer = findViewById(R.id.fermerButton)
        btnTue = findViewById(R.id.tuerButton)

        val eod = EcoueteurOffreDialog()

        btnTue.setOnClickListener(eod)
        btnFermer.setOnClickListener(eod)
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