package com.example.zombie_app

import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Toast
import androidx.annotation.NonNull
import com.example.zombie_app.MapActivity

class InscriptionDialog(@NonNull val parent : MainActivity) : Dialog(parent) {
    lateinit var fermerBtn : Button
    lateinit var inscriptionBtn : Button
    lateinit var champPrenom : EditText
    lateinit var champNomFamille : EditText
    lateinit var champChoisirMotDePasse : EditText
    lateinit var champDateNaissance : EditText
    lateinit var champPhrase : EditText
    lateinit var chasseurRadio : RadioButton
    lateinit var utilisateurRadio : RadioButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.inscription_dialog)

        fermerBtn = findViewById(R.id.fermerBtn)
        inscriptionBtn = findViewById(R.id.inscriptionBtn)
        champPrenom = findViewById(R.id.champPrenom)
        champNomFamille = findViewById(R.id.champNomFamille)
        champChoisirMotDePasse = findViewById(R.id.champChoisirMotDePasse)
        champDateNaissance = findViewById(R.id.champDateNaissance)
        champPhrase = findViewById(R.id.champPhrase)
        chasseurRadio = findViewById(R.id.chasseurRadio)
        utilisateurRadio = findViewById(R.id.utilisateurRadio)

        inscriptionBtn.setOnClickListener{

            // La requete !!

            Toast.makeText(parent, "Créer un utlisateur avec l'api", Toast.LENGTH_SHORT).show()

        }
        fermerBtn.setOnClickListener{

            dismiss()
        }
    }

}
