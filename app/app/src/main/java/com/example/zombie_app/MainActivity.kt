package com.example.zombie_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.zombie_app.InscriptionDialog

class MainActivity : AppCompatActivity() {
    lateinit var btnConnecter : Button
    lateinit var btnInscription : Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Les appels réseau ont été retirés de onCreate pour améliorer le temps de démarrage.

        btnConnecter = findViewById(R.id.btnConnecter)
        btnInscription = findViewById(R.id.btnInscription)

        btnConnecter.setOnClickListener{
            // Initialisation ici pour avoir les utilisateurs avant la tentative de connexion
            ModeleUtilisateur.initialiser(applicationContext)
            val dialog = ConnecterDialog(this@MainActivity)
            dialog.show()
        }
        btnInscription.setOnClickListener{
            // Initialisation ici pour valider l'inscription (unicité du nom, etc.)
            ModeleUtilisateur.initialiser(applicationContext)
            val dialog = InscriptionDialog(this@MainActivity)
            dialog.show()
        }
    }
}