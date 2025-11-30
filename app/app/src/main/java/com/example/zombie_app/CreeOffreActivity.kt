package com.example.zombie_app

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.Request.Method
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime

class CreeOffreActivity : AppCompatActivity() {

    lateinit var champDescription : EditText
    lateinit var spinnerZombie : Spinner
    lateinit var champRecompense : EditText
    lateinit var btnCree : Button
    lateinit var btnImporter : Button
    lateinit var btnPrendrePhoto : Button
    lateinit var previewPhoto : ImageView

    var listeNbrZombie = ArrayList<String>()
    var lanceur: ActivityResultLauncher<Intent>? = null

    var url = "http://159.203.33.230/api.php"
    var nbrZombieChoisi : String = "0"
    var date : LocalDateTime = LocalDateTime.now()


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

        listeNbrZombie.add("-- Nombre de zombie --")
        listeNbrZombie.add("1")
        listeNbrZombie.add("2")
        listeNbrZombie.add("3")
        listeNbrZombie.add("4")
        listeNbrZombie.add("5")

        val adapterNbrZombie = ArrayAdapter(this, android.R.layout.simple_list_item_1, listeNbrZombie)
        spinnerZombie.adapter = adapterNbrZombie

        val ec = Ecouteur()

        btnCree.setOnClickListener(ec)
        btnImporter.setOnClickListener(ec)
        btnPrendrePhoto.setOnClickListener(ec)

        lanceur = registerForActivityResult(ActivityResultContracts.StartActivityForResult(), CallBackPhoto())
    }

    inner class CallBackPhoto : ActivityResultCallback<ActivityResult>
    {
        override fun onActivityResult(result: ActivityResult) {
            val extras = result.data!!.extras
            val bitmap = extras!!.get("data") as Bitmap
            previewPhoto.setImageBitmap(bitmap)
        }

    }

    inner class Ecouteur : View.OnClickListener, AdapterView.OnItemSelectedListener {
        override fun onClick(v: View?) {
            if ( v == btnCree) {

                var position = Modele.markerTemp

                val queue = Volley.newRequestQueue(this@CreeOffreActivity)

                val jsonObject = JSONObject().apply {

                    put("date_creation", date)
                    put("description", champDescription.text.toString())
                    put("longitude", position.longitude)
                    put("latitude", position.lattitude)
                    put("recompense", champRecompense.text.toString())
                    put("nombre_zombie", nbrZombieChoisi.toInt())
                    put("accompli", "f")
                    put("image", null)
                }

                val jsonRequest = JsonObjectRequest (
                    Request.Method.POST, url, jsonObject,
                    { response ->
                        Log.d("VOLLEY", "Response: $response")
                    },
                    { error ->
                        Log.e("VOLLEY", "Error: ${error.message}")
                    }
                )

                queue.add(jsonRequest)

                finish()

            }
            else if (v == btnImporter) {

            }
            else if (v == btnPrendrePhoto) {
                lanceur?.launch(Intent (MediaStore.ACTION_IMAGE_CAPTURE))
            }


        }

        override fun onItemSelected(
            parent: AdapterView<*>?,
            view: View?,
            position: Int,
            id: Long
        ) {
            nbrZombieChoisi = spinnerZombie.selectedItem.toString()
        }

        override fun onNothingSelected(parent: AdapterView<*>?) {
            TODO("Not yet implemented")
        }

    }


}