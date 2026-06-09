package com.example.zombie_app

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Toast
import androidx.annotation.NonNull
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

class InscriptionDialog(@NonNull val parent: MainActivity) : Dialog(parent) {
    lateinit var fermerBtn: Button
    lateinit var inscriptionBtn: Button
    lateinit var champUserName: EditText
    lateinit var champMotDePasse: EditText
    lateinit var champDateNaissance: EditText
    lateinit var champPhrase: EditText
    lateinit var chasseurRadio: RadioButton
    lateinit var utilisateurRadio: RadioButton

    var dateNaissance: LocalDate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.inscription_dialog)

        fermerBtn = findViewById(R.id.fermerBtn)
        inscriptionBtn = findViewById(R.id.inscriptionBtn)
        champUserName = findViewById(R.id.champUserName)
        champMotDePasse = findViewById(R.id.champMotDePasse)
        champDateNaissance = findViewById(R.id.champDateNaissance)
        champPhrase = findViewById(R.id.champPhrase)
        chasseurRadio = findViewById(R.id.chasseurRadio)
        utilisateurRadio = findViewById(R.id.utilisateurRadio)

        champDateNaissance.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                parent,
                { _, year, month, day ->
                    val formatter = DateTimeFormatter.ofPattern("d/M/yyyy")
                    dateNaissance = LocalDate.parse("$day/${month + 1}/$year", formatter)
                    champDateNaissance.setText(dateNaissance.toString())
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        inscriptionBtn.setOnClickListener {
            val nouvelId = (ModeleUtilisateur.valeur?.listsUtilisateur?.keys?.maxOrNull() ?: 0) + 1
            val position = MarkerPosition(45.5017, -73.5673)
            val now = LocalDateTime.now().toString()

            val utilisateur: Utilisateur = if (chasseurRadio.isChecked) {
                Chasseur(
                    id = nouvelId,
                    position = position,
                    nomUsager = champUserName.text.toString(),
                    motDePasse = champMotDePasse.text.toString(),
                    photo = "",
                    dateCreationCompte = now,
                    dateNaissance = dateNaissance?.toString() ?: "",
                    phrasePerso = champPhrase.text.toString(),
                    nb_pas = 0,
                    nb_zombie_tue = 0,
                    cote = 0.0
                )
            } else {
                Demandeur(
                    id = nouvelId,
                    position = position,
                    nomUsager = champUserName.text.toString(),
                    motDePasse = champMotDePasse.text.toString(),
                    photo = "",
                    dateCreationCompte = now,
                    dateNaissance = dateNaissance?.toString() ?: "",
                    phrasePerso = champPhrase.text.toString()
                )
            }

            ModeleUtilisateur.valeur?.listsUtilisateur?.put(nouvelId, utilisateur)
            ModeleUtilisateur.valeur?.let { ModeleUtilisateur.updateValeur(it) }
            Toast.makeText(parent, "Inscription réussie !", Toast.LENGTH_SHORT).show()
            dismiss()
        }

        fermerBtn.setOnClickListener { dismiss() }
    }
}
