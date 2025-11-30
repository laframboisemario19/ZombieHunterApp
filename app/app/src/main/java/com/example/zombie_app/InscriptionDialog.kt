package com.example.zombie_app

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Toast
import androidx.annotation.NonNull
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

class InscriptionDialog(@NonNull val parent : MainActivity) : Dialog(parent) {
    lateinit var fermerBtn : Button
    lateinit var inscriptionBtn : Button
    lateinit var champUserName : EditText
    lateinit var champMotDePasse : EditText
    lateinit var champDateNaissance : EditText
    lateinit var champPhrase : EditText
    lateinit var chasseurRadio : RadioButton
    lateinit var utilisateurRadio : RadioButton

    var dateNaissance : LocalDate? = null

    var url = "http://159.203.33.230/api_utilisateur.php"
    var date : LocalDateTime = LocalDateTime.now()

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
            val annee = calendar.get(Calendar.YEAR)
            val mois = calendar.get(Calendar.MONTH)
            val jour = calendar.get(Calendar.DAY_OF_MONTH)
            val datePickerDialog = DatePickerDialog(
                parent,
                { _, year, monthOfYear, dayOfMonth ->
                    val formatter = DateTimeFormatter.ofPattern("d/M/yyyy")
                    dateNaissance = LocalDate.parse("$dayOfMonth/${monthOfYear + 1}/$year", formatter)
                    champDateNaissance.setText(dateNaissance.toString())
                },
                annee, mois, jour
            )

            datePickerDialog.show()
        }


        inscriptionBtn.setOnClickListener{
            var chasseur = "false"
            if (chasseurRadio.isChecked) {
                chasseur = "true"
            }

            // La requete !!
            //var position = ModeleOffre.markerTemp

            val queue = Volley.newRequestQueue(parent)

//            val jsonObject = JSONObject().apply {
//
//                put("phrase_perso", "cest lapocalypse")
//                put("longitude", -73.5673)
//                put("latitude", 45.5017)
//                put("date_naissance", "1990-05-15")
//                put("nombre_zombie_tue", 0)
//                put("nombre_accompli", 0)
//                put("nombre_pas", 0)
//                put("nom_utilisateur", "Fred")
//                put("mot_de_passe", "password456")
//                put("est_chasseur", true)
//                put("est_connecte", true)
//                put("rating", 0)
//                put("photo", null)
//
//            }
//
//            val jsonRequest = JsonObjectRequest (
//                Request.Method.POST, url, jsonObject,
//                { response ->
//                    Log.d("VOLLEY", "Response: $response")
//                },
//                { error ->
//                    Log.e("VOLLEY", "Error: ${error.message}")
//                }
//            )
//
//            queue.add(jsonRequest)

            val params = HashMap<String, String>().apply {
                put("phrase_perso", champPhrase.text.toString())
                put("longitude", "-73.5673")
                put("latitude", "45.5017")
                put("date_naissance", dateNaissance.toString())
                put("nom_utilisateur", champUserName.text.toString())
                put("mot_de_passe", champMotDePasse.text.toString())
                put("est_chasseur", chasseur)
                put("photo", "")
            }

            val stringRequest = object : StringRequest(
                Method.POST, url,
                { response -> Log.d("VOLLEY", "Response: $response") },
                { error -> Log.e("VOLLEY", "Error: ${error.message}") }
            ) {
                override fun getParams(): MutableMap<String, String> = params
            }

            queue.add(stringRequest)

            dismiss()
        }

        fermerBtn.setOnClickListener{

            dismiss()
        }
    }

}
