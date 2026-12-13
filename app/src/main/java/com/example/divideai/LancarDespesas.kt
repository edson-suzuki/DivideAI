package com.example.divideai

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.divideai.database.DatabaseHandler
import com.example.divideai.entity.Despesa

class LancarDespesas : AppCompatActivity() {

    private lateinit var banco: DatabaseHandler
    private lateinit var etValor: EditText
    private lateinit var cbDespesaCompartilhada: CheckBox
    private lateinit var btAdicionarDespesa: Button
    private lateinit var btVoltar: Button
    private lateinit var spQuemPaga: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContentView(R.layout.activity_lancar_despesas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)
        etValor = findViewById(R.id.etValor)
        cbDespesaCompartilhada = findViewById(R.id.cbDespesaCompartilhada)
        spQuemPaga = findViewById(R.id.spQuemPaga)
        btAdicionarDespesa = findViewById(R.id.btAdicionarDespesa)
        btVoltar = findViewById(R.id.btVoltar)

        carregarPessoasNoSpinner()
        configurarCheckbox()
        configurarBotaoAdicionar()

        btVoltar.setOnClickListener {
            finish()
        }
    }

    private fun configurarBotaoAdicionar() {
        btAdicionarDespesa.setOnClickListener {
            val textoValor = etValor.text.toString().replace(",", ".").trim()
            val valor = textoValor.toDoubleOrNull()

            if ((valor == null) || (valor <= 0.0)) {
                etValor.error = getString(R.string.error_valor_invalido)
                return@setOnClickListener
            }

            val compartilhada = cbDespesaCompartilhada.isChecked
            val pessoaSelecionada: String? = if (compartilhada) {
                null // ignorado quando a despesa é compartilhada
            } else {
                spQuemPaga.selectedItem?.toString()
            }

            if (!compartilhada && pessoaSelecionada.isNullOrBlank()) {
                Toast.makeText(
                    this,
                    getString(R.string.toast_cadastre_pessoas),
                    Toast.LENGTH_SHORT,
                ).show()
                return@setOnClickListener
            }

            val despesa = Despesa(
                valor = valor,
                compartilhada = compartilhada,
                pessoaNome = pessoaSelecionada,
            )
            val idInserido = banco.inserirDespesa(despesa)
            if (idInserido != -1L) {
                Toast.makeText(
                    this,
                    getString(R.string.toast_despesa_adicionada),
                    Toast.LENGTH_SHORT,
                ).show()
                etValor.setText("")
                cbDespesaCompartilhada.isChecked = false
                spQuemPaga.isEnabled = true
            } else {
                Toast.makeText(
                    this,
                    getString(R.string.toast_erro_salvar_despesa),
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    private fun configurarCheckbox() {
        cbDespesaCompartilhada.setOnCheckedChangeListener { _, isChecked ->
            // Quando marcada, desabilita o Spinner; quando desmarcada, reabilita
            spQuemPaga.isEnabled = !isChecked
        }
    }

    private fun carregarPessoasNoSpinner() {
        val pessoas = banco.buscarPessoasParaRatear()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, pessoas)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spQuemPaga.adapter = adapter
    }
}