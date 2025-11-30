package com.example.zombie_app

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.time.LocalDateTime

class CreeOffreActivity : AppCompatActivity() {

    lateinit var champDescription: EditText
    lateinit var spinnerZombie: Spinner
    lateinit var champRecompense: EditText
    lateinit var btnCree: Button
    lateinit var btnImporter: Button
    lateinit var btnPrendrePhoto: Button
    lateinit var previewPhoto: ImageView

    var listeNbrZombie = ArrayList<String>()
    var lanceur: ActivityResultLauncher<Intent>? = null

    var url = "http://159.203.33.230/api.php"
    var nbrZombieChoisi: String = "0"
    var date: LocalDateTime = LocalDateTime.now()

    // 💡 Variable pour stocker la photo après la capture/importation
    private var photoBitmap: Bitmap? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cree_offre)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        champDescription = findViewById(R.id.champDescription)
        spinnerZombie = findViewById(R.id.spinnerZombie)
        champRecompense = findViewById(R.id.champRecompense)
        btnCree = findViewById(R.id.btnCree)
        btnImporter = findViewById(R.id.btnImporter)
        btnPrendrePhoto = findViewById(R.id.btnPrendrePhoto)
        previewPhoto = findViewById(R.id.previewImage)

        // Initialisation du spinner
        listeNbrZombie.add("-- Nombre de zombie --")
        for (i in 1..5) listeNbrZombie.add(i.toString())
        val adapterNbrZombie = ArrayAdapter(this, android.R.layout.simple_list_item_1, listeNbrZombie)
        spinnerZombie.adapter = adapterNbrZombie

        val ec = Ecouteur()

        btnCree.setOnClickListener(ec)
        // 💡 IMPORTER : Ajout de la logique pour importer (Intent.ACTION_GET_CONTENT)
        btnImporter.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
            }
            lanceur?.launch(intent)
        }
        btnPrendrePhoto.setOnClickListener(ec)
        spinnerZombie.onItemSelectedListener = ec // Ajout de l'écouteur pour le spinner

        lanceur = registerForActivityResult(ActivityResultContracts.StartActivityForResult(), CallBackPhoto())
    }

    // --- Utilitaires ---

    fun bitmapToString(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        // Compression en JPEG pour réduire la taille (100 = meilleure qualité)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    // --- Callbacks et Listeners ---

    inner class CallBackPhoto : ActivityResultCallback<ActivityResult> {
        override fun onActivityResult(result: ActivityResult) {
            if (result.resultCode == RESULT_OK) {
                val data = result.data
                if (data != null) {
                    val bitmap: Bitmap? = if (data.data != null) {
                        // Image sélectionnée (Importer)
                        MediaStore.Images.Media.getBitmap(contentResolver, data.data)
                    } else {
                        // Photo prise (Prendre Photo)
                        data.extras?.get("data") as? Bitmap
                    }

                    if (bitmap != null) {
                        photoBitmap = bitmap
                        previewPhoto.setImageBitmap(bitmap)
                    } else {
                        Toast.makeText(this@CreeOffreActivity, "Erreur de capture/importation de photo", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    inner class Ecouteur : View.OnClickListener, AdapterView.OnItemSelectedListener {
        override fun onClick(v: View?) {
            if (v == btnCree) {
                // Validation basique
                if (champDescription.text.isEmpty() || champRecompense.text.isEmpty() || nbrZombieChoisi == "0") {
                    Toast.makeText(this@CreeOffreActivity, "Veuillez remplir tous les champs requis et choisir un nombre de zombies.", Toast.LENGTH_LONG).show()
                    return
                }

                // 💡 Préparation de l'image (si disponible)
                val photoBase64 = photoBitmap?.let { bitmapToString(it) } ?: "null"

                val position = ModeleOffre.markerTemp

                // 💡 UTILISER LA QUEUE DE ModeleOffre
                val queue = ModeleOffre.queue ?: run {
                    Toast.makeText(this@CreeOffreActivity, "Erreur : La file d'attente réseau n'est pas initialisée.", Toast.LENGTH_LONG).show()
                    return
                }

                val jsonObject = JSONObject().apply {
                    put("date_creation", date)
                    put("description", champDescription.text.toString())
                    put("longitude", position.longitude)
                    put("latitude", position.lattitude)
                    put("recompense", champRecompense.text.toString())
                    put("nombre_zombie", nbrZombieChoisi.toInt())
                    put("accompli", "f")
                    put("photo", if (photoBase64 == "null") JSONObject.NULL else photoBase64) // Envoyer null si pas de photo
                }

                val jsonRequest = JsonObjectRequest(
                    Request.Method.POST, url, jsonObject,
                    { response ->
                        Log.d("VOLLEY_POST", "Response: $response")

                        // 🚀 CORRECTION CRITIQUE 1 : Mise à jour immédiate du modèle local
                        try {
                            // L'API devrait retourner l'offre nouvellement créée, y compris son ID
                            val id = response.optInt("id", -1)
                            if (id != -1) {
                                val nouvelleOffre = Offre(
                                    id = id, // Utiliser l'ID retourné par l'API
                                    accompli = false,
                                    date = date.toString(),
                                    nbZombies = nbrZombieChoisi.toInt(),
                                    description = champDescription.text.toString(),
                                    photo = response.optString("photo", photoBase64), // Utiliser l'URL/Base64 retourné
                                    recompense = champRecompense.text.toString(),
                                    position = position
                                )
                                // Notifier les observateurs (MapActivity)
                                ModeleOffre.ajouterOffre(nouvelleOffre)
                                Toast.makeText(this@CreeOffreActivity, "Offre créée avec succès!", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Log.e("MODEL_UPDATE", "Erreur lors de la mise à jour locale de l'offre: ${e.message}")
                        }

                        // Fermer l'activité après le succès
                        this@CreeOffreActivity.finish()
                    },
                    { error ->
                        Log.e("VOLLEY_POST", "Error: ${error.message}", error)
                        Toast.makeText(this@CreeOffreActivity, "Erreur lors de la création de l'offre.", Toast.LENGTH_LONG).show()
                    }
                )

                queue.add(jsonRequest)

            }
            // 💡 btnImporter est maintenant géré directement dans onCreate
            else if (v == btnPrendrePhoto) {
                lanceur?.launch(Intent(MediaStore.ACTION_IMAGE_CAPTURE))
            }
        }

        override fun onItemSelected(
            parent: AdapterView<*>?,
            view: View?,
            position: Int,
            id: Long
        ) {
            // Le premier élément est "-- Nombre de zombie --"
            nbrZombieChoisi = if (position == 0) "0" else listeNbrZombie[position]
        }

        override fun onNothingSelected(parent: AdapterView<*>?) {
            // Rien à faire
        }
    }
}