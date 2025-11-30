package com.example.zombie_app

import android.app.Dialog
import android.content.Intent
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

            val enteredUsername = champNom.text.toString()
            val enteredPassword = champMotDePasse.text.toString()

            val liste = ModeleUtilisateur.valeur

            if (liste == null) {
                Toast.makeText(parent, "Les utilisateurs ne sont pas encore chargés", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val utilisateurTrouve = liste.listsUtilisateur.values.find {
                it.nomUsager == enteredUsername && it.motDePasse == enteredPassword
            }

            if (utilisateurTrouve != null) {
                Toast.makeText(parent, "Connexion réussie: ${utilisateurTrouve.nomUsager}", Toast.LENGTH_SHORT).show()
                val i = Intent(parent, MapActivity::class.java)
                parent.startActivity(i)
            } else {
                Toast.makeText(parent, "Nom d'utilisateur ou mot de passe incorrect", Toast.LENGTH_SHORT).show()
            }
        }

        annulerBtn.setOnClickListener{

            dismiss()
        }
    }
}
