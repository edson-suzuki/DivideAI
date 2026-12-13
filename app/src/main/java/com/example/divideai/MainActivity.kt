package com.example.divideai

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var btCadatroPessoa : Button
    private lateinit var btLancarDespesas : Button

    private lateinit var  btRatearConta : Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btCadatroPessoa = findViewById(R.id.btCadastroPessoa)
        btLancarDespesas = findViewById(R.id.btLancarDespesas)
        btRatearConta = findViewById(R.id.btRatearConta)

        btCadatroPessoa.setOnClickListener {
            val intent = Intent( this, cadastroPessoa::class.java)
            startActivity(intent)
        }

        btLancarDespesas.setOnClickListener {
            val intent = Intent( this, LancarDespesas::class.java)
            startActivity(intent)
        }
    }
}