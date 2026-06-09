package com.example.zombie_app

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ImageView
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide

import android.util.Base64
import android.util.Log
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.io.ByteArrayOutputStream

class OffreActivity : AppCompatActivity() , ObservateurOffres {
    lateinit var liste : ListView
    private lateinit var dataList: ArrayList<HashMap<String, Any>>
    private lateinit var offreAdapter: monAdapter
    var lanceur: ActivityResultLauncher<Intent>? = null
    var mImageView: ImageView? = null
    var clickedImageView: ImageView? = null
    var clickedPosition : Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_offre)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        liste = findViewById(R.id.liste_offres)
        liste.setOnItemClickListener{ _,view,position,_ ->
            clickedPosition = position
            val offreChoisie = view as CardView
            val recomp = offreChoisie.findViewById<TextView>(R.id.offre_recompense).text
            clickedImageView = offreChoisie.findViewById(R.id.offre_photo)
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Confirmez que la tâche est accomplie")
            builder.setMessage("Veuillez prendre une photo, une fois confirmé, vous allez recevoir la recompense suivant: ${recomp.toString()}")

            builder.setPositiveButton("Prendre Photo") { dialog, which ->
                val i = Intent ( MediaStore.ACTION_IMAGE_CAPTURE)
                lanceur?.launch(i)
            }
            builder.setNegativeButton("Annuler") { dialog, which ->
            }
            val dialog = builder.create()
            dialog.show()
        }
        lanceur = registerForActivityResult(ActivityResultContracts.StartActivityForResult(), CallBackPhoto())

        dataList = ArrayList()
        offreAdapter = monAdapter(this,
            dataList,
            R.layout.composante_offre,
            arrayOf("accompli","date", "nbZombies", "description","recompense", "longitude", "lattitude"),
            intArrayOf(R.id.offre_accompli,R.id.offre_date, R.id.nombre_zombies ,
                R.id.offre_description,R.id.offre_recompense, R.id.offre_longitude, R.id.offre_latitude))

        liste.adapter = offreAdapter
    }

    inner class CallBackPhoto : ActivityResultCallback<ActivityResult> {
        override fun onActivityResult(result: ActivityResult) {
            if (result.resultCode != RESULT_OK) return
            val bitmap: Bitmap = result.data?.extras?.get("data") as? Bitmap ?: return
            mImageView?.setImageBitmap(bitmap)
            bitmap.let {
                clickedImageView?.setImageBitmap(it)
            }

            val photoBase64 = bitmapToString(bitmap)

            val itemData = dataList.getOrNull(clickedPosition ?: return)

            val offreId = itemData?.get("id") as? Int

            if (offreId == null) {
                Toast.makeText(applicationContext, "Erreur: ID de l'offre introuvable dans la liste.", Toast.LENGTH_SHORT).show()
                return
            }

            val offre = ModeleOffre.valeur?.listsOffres?.get(offreId)

            if (offre != null){

                ModeleOffre.updateAccompli(offre.id, photoBase64)

            } else {
                Toast.makeText(applicationContext, "Erreur: Offre ID $offreId introuvable dans le modèle.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun bitmapToString(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    inner class monAdapter(context :Context,
                           data : ArrayList<HashMap<String,
                                   Any>>, resource: Int, from :Array<String>,
                           to : IntArray): SimpleAdapter(context, data, resource, from, to) {
        override fun setViewImage(v: ImageView, value: String) {
            Glide.with(this@OffreActivity).load(value).into(v)

        }
    }

    override fun onStart() {
        super.onStart()
        ModeleOffre.addObsOffre(this)


        ModeleOffre.initialiser(applicationContext)
    }

    override fun onStop() {
        super.onStop()
        ModeleOffre.removeObsOffre(this)
    }

    override fun changerListeOffres(nouvelleListe: ListeOffre) {
        runOnUiThread {

            val newData = ModeleOffre.listeOffreToAdapter(nouvelleListe)

            dataList.clear()
            dataList.addAll(newData)

            offreAdapter.notifyDataSetChanged()
        }
    }

    override fun changerOffre(id: Int, nouvelleOffre: Offre) {
        changerListeOffres(ModeleOffre.valeur ?: return)
    }

    override fun ajoutOffre(nouvelleOffre: Offre) {
        changerListeOffres(ModeleOffre.valeur ?: return)
    }
}