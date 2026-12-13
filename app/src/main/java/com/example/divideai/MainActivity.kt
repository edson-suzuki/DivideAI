package com.example.divideai

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.divideai.database.DatabaseHandler
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var banco: DatabaseHandler
    private lateinit var btCadatroPessoa : Button
    private lateinit var btLancarDespesas : Button
    private lateinit var btRatearConta : Button
    private lateinit var btIniciarNovoRateio : Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)
        btCadatroPessoa = findViewById(R.id.btCadastroPessoa)
        btLancarDespesas = findViewById(R.id.btLancarDespesas)
        btRatearConta = findViewById(R.id.btRatearConta)
        btIniciarNovoRateio = findViewById(R.id.btIniciarNovoRateio)

        btCadatroPessoa.setOnClickListener {
            val intent = Intent( this, cadastroPessoa::class.java)
            startActivity(intent)
        }

        btLancarDespesas.setOnClickListener {
            val intent = Intent( this, LancarDespesas::class.java)
            startActivity(intent)
        }

        btRatearConta.setOnClickListener {
            val intent = Intent(this, RatearDespesas::class.java)
            startActivity(intent)
        }

        btIniciarNovoRateio.setOnClickListener {
            confirmarNovoRateio()
        }
    }

    private fun confirmarNovoRateio() {
        val qtdPessoas = banco.buscarPessoasParaRatear().size
        val qtdDespesas = banco.buscarDespesas().size

        if (qtdPessoas == 0 && qtdDespesas == 0) {
            Toast.makeText(
                this,
                "O rateio atual já está vazio. Cadastre pessoas para começar.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Iniciar novo rateio?")
            .setMessage(
                "Isso irá apagar $qtdPessoas participante(s) e $qtdDespesas despesa(s) do rateio atual.\n\n" +
                    "Os nomes salvos para autocompletar serão mantidos."
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Limpar e iniciar") { _, _ ->
                banco.limparDespesas()
                banco.limparPessoaParaRatear()
                Toast.makeText(
                    this,
                    "Novo rateio iniciado! Dados do rateio anterior foram limpos.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }
}