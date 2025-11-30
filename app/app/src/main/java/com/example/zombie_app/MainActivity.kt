package com.example.zombie_app

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    lateinit var aide : Button
    lateinit var chasse : Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Modele.initialiser(applicationContext)
        aide = findViewById(R.id.aide)
        chasse = findViewById(R.id.chasse)

        aide.setOnClickListener{
            val i = Intent(this@MainActivity, MapActivity::class.java)
            i.putExtra("situation", "aide")
            startActivity(i)
        }
        chasse.setOnClickListener{
            val i = Intent(this@MainActivity, MapActivity::class.java)
            i.putExtra("situation", "chasse")
            startActivity(i)
        }

    }

}

