package com.example.zombie_app

import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.NonNull

class ConnecterDialog(@NonNull val parent : MainActivity) : Dialog(parent) {
    lateinit var annulerBtn : Button
    lateinit var okBtn : Button
    lateinit var champNom : EditText
    lateinit var champMotDePasse : EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.connecter_dialog)

        annulerBtn = findViewById(R.id.fermerBtn)
        okBtn = findViewById(R.id.inscriptionBtn)
        champNom = findViewById(R.id.champPrenom)
        champMotDePasse = findViewById(R.id.champChoisirMotDePasse)

        okBtn.setOnClickListener{

            // La requete !!

            Toast.makeText(parent, "Enoyer requete voir si user existe", Toast.LENGTH_SHORT).show()

        }
        annulerBtn.setOnClickListener{

            dismiss()
        }
    }

}
