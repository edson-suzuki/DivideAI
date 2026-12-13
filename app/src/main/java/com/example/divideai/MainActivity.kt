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
    private lateinit var btCadastroPessoa: Button
    private lateinit var btLancarDespesas: Button
    private lateinit var btRatearConta: Button
    private lateinit var btIniciarNovoRateio: Button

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
        btCadastroPessoa = findViewById(R.id.btCadastroPessoa)
        btLancarDespesas = findViewById(R.id.btLancarDespesas)
        btRatearConta = findViewById(R.id.btRatearConta)
        btIniciarNovoRateio = findViewById(R.id.btIniciarNovoRateio)

        btCadastroPessoa.setOnClickListener {
            val intent = Intent(this, CadastroPessoa::class.java)
            startActivity(intent)
        }

        btLancarDespesas.setOnClickListener {
            val intent = Intent(this, LancarDespesas::class.java)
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

        if ((qtdPessoas == 0) && (qtdDespesas == 0)) {
            Toast.makeText(
                this,
                getString(R.string.toast_rateio_vazio),
                Toast.LENGTH_SHORT,
            ).show()
            return
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_novo_rateio_titulo)
            .setMessage(getString(R.string.dialog_novo_rateio_mensagem, qtdPessoas, qtdDespesas))
            .setNegativeButton(R.string.dialog_cancelar, null)
            .setPositiveButton(R.string.dialog_limpar_iniciar) { _, _ ->
                banco.limparDespesas()
                banco.limparPessoaParaRatear()
                Toast.makeText(
                    this,
                    getString(R.string.toast_novo_rateio_iniciado),
                    Toast.LENGTH_SHORT,
                ).show()
            }
            .show()
    }
}