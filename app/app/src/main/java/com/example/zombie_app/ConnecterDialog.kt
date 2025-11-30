package com.example.zombie_app

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.NonNull
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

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
            Toast.makeText(parent, "allo", Toast.LENGTH_SHORT).show()
            val url = "http://159.203.33.230/api_utilisateur.php"

            // 1. Créer le corps JSON de la requête
            val jsonBody = JSONObject().apply {
                put("login", true)
                put("nom_utilisateur", champNom.text.toString())
                put("mot_de_passe", champMotDePasse.text.toString())
            }

            // 2. Créer la requête Volley
            val request = JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonBody,
                { response ->Log.d("VOLLEY", "Response: $response")
                    // Succès de la réponse du serveur
                    val success = response.optBoolean("success", false)
                    if (success) {
                        // Login réussi
                        Toast.makeText(parent, "hello", Toast.LENGTH_SHORT).show()
                        val userData = response.optJSONObject("user")
                        val i = Intent(parent, MapActivity::class.java)
                        parent.startActivity(i)

                    } else {
                        // Identifiants incorrects ou autre erreur métier
                        val message = response.optString("message", "Erreur d'authentification inconnue")

                    }
                },
                { error ->Log.e("VOLLEY", "Error: ${error.message}")
                    // Erreur réseau ou du serveur (timeout, 404, 500, etc.)

                }
            )

            // 3. Ajouter la requête à la file d'attente
            Volley.newRequestQueue(parent).add(request)


        }

//            val enteredUsername = champNom.text.toString()
//            val enteredPassword = champMotDePasse.text.toString()
//
//            val liste = ModeleUtilisateur.valeur
//
//            if (liste == null) {
//                Toast.makeText(parent, "Les utilisateurs ne sont pas encore chargés", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
//
//            val utilisateurTrouve = liste.listsUtilisateur.values.find {
//                it.nomUsager == enteredUsername && it.motDePasse == enteredPassword
//            }
//
//            if (utilisateurTrouve != null) {
//                Toast.makeText(parent, "Connexion réussie: ${utilisateurTrouve.nomUsager}", Toast.LENGTH_SHORT).show()
//                val i = Intent(parent, MapActivity::class.java)
//                parent.startActivity(i)
//            } else {
//                Toast.makeText(parent, "Nom d'utilisateur ou mot de passe incorrect", Toast.LENGTH_SHORT).show()
//            }
// v2 ---
//            val url = "http://159.203.33.230/api_utilisateur.php"
//
//            val jsonBody = JSONObject()
//            jsonBody.put("nom_utilisateur", champNom.text.toString())
//            jsonBody.put("mot_de_passe", champMotDePasse.text.toString())
//
//            val request = JsonObjectRequest(
//                Request.Method.POST, url, jsonBody,
//                { response ->
//                    val success = response.optBoolean("success", false)
//                    if (success) {
//                        val user = response.getJSONObject("user")
//                        val id = user.getInt("id")
//                        val nom = user.getString("nom_utilisateur")
//                    } else {
//                        val message = response.optString("message", "Erreur")
//
//                    }
//                },
//                { error ->
//
//                }
//            )
//
//            Volley.newRequestQueue(parent).add(request)


        annulerBtn.setOnClickListener{

            dismiss()
        }
    }
}
