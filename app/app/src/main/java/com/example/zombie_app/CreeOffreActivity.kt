package com.example.zombie_app

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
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
        listeNbrZombie.add("5 et plus")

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

    inner class Ecouteur : View.OnClickListener {
        override fun onClick(v: View?) {
            if ( v == btnCree) {
                var position = Modele.markerTemp
            }
            else if (v == btnImporter) {

            }
            else if (v == btnPrendrePhoto) {
                lanceur?.launch(Intent (MediaStore.ACTION_IMAGE_CAPTURE))
            }
        }

    }


}