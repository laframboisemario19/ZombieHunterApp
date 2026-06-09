package com.example.zombie_app

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.NonNull

class ConnecterDialog(@NonNull val parent: MainActivity) : Dialog(parent) {
    lateinit var annulerBtn: Button
    lateinit var okBtn: Button
    lateinit var champNom: EditText
    lateinit var champMotDePasse: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.connecter_dialog)

        annulerBtn = findViewById(R.id.fermerBtn)
        okBtn = findViewById(R.id.inscriptionBtn)
        champNom = findViewById(R.id.champPrenom)
        champMotDePasse = findViewById(R.id.champChoisirMotDePasse)

        okBtn.setOnClickListener {
            val username = champNom.text.toString().trim()
            val password = champMotDePasse.text.toString()
            val user = ModeleUtilisateur.valeur?.listsUtilisateur?.values
                ?.find { it.nomUsager == username && it.motDePasse == password }
            if (user != null) {
                ModeleUtilisateur.joueurId = user.id
                parent.startActivity(Intent(parent, MapActivity::class.java))
            } else {
                Toast.makeText(parent, "Identifiants incorrects.", Toast.LENGTH_SHORT).show()
            }
        }

        annulerBtn.setOnClickListener { dismiss() }
    }
}
