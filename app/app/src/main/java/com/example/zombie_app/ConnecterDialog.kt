package com.example.zombie_app

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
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
            val url = "http://159.203.33.230/api_utilisateur.php"

            val jsonBody = JSONObject().apply {
                put("login", true)
                put("nom_utilisateur", champNom.text.toString())
                put("mot_de_passe", champMotDePasse.text.toString())
            }

            val request = JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonBody,
                { response ->
                    val success = response.optBoolean("success", false)
                    if (success) {
                        val userData = response.optJSONObject("user")
                        ModeleUtilisateur.joueurId = userData.getInt("id")
                        val i = Intent(parent, MapActivity::class.java)
                        parent.startActivity(i)
                    } else {
                        val message = response.optString("message", "Identifiants incorrects.")
                        Toast.makeText(parent, message, Toast.LENGTH_SHORT).show()
                    }
                },
                { _ ->
                    Toast.makeText(parent, "Erreur réseau. Veuillez réessayer.", Toast.LENGTH_SHORT).show()
                }
            )

            Volley.newRequestQueue(parent).add(request)

        }


        annulerBtn.setOnClickListener{

            dismiss()
        }
    }
}
