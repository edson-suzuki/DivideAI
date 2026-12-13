package com.example.divideai

import android.os.Bundle
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.divideai.adapter.NomeListaAdapter
import com.example.divideai.database.DatabaseHandler
import com.example.divideai.entity.Pessoa

class CadastroPessoa : AppCompatActivity() {

    private lateinit var banco: DatabaseHandler
    private lateinit var actvNome: AutoCompleteTextView
    private lateinit var btCadastrar: Button
    private lateinit var btVoltar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_cadastro_pessoa)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)
        actvNome = findViewById(R.id.actvNome)
        btCadastrar = findViewById(R.id.btCadastrar)
        btVoltar = findViewById(R.id.btVoltar)

        val nomes = banco.listarNomesTodasPessoas().toMutableList()
        val adapter = NomeListaAdapter(this, nomes)

        actvNome.setAdapter(adapter)
        actvNome.threshold = 1 // mostra sugestões a partir da 1ª letra digitada

        btCadastrar.setOnClickListener {
            val nome = actvNome.text.toString().trim()
            if (nome.isEmpty()) {
                actvNome.error = getString(R.string.error_digite_nome)
                return@setOnClickListener
            }

            val pessoa = Pessoa(nome = nome)

            // Salva no histórico geral (ignora se já existir por causa do UNIQUE)
            banco.inserirTodasAsPessoas(pessoa)

            // Salva na lista de pessoas do rateio atual
            banco.inserirPessoaParaRatear(pessoa)

            // Atualiza o AutoComplete com a lista nova do banco
            adapter.clear()
            adapter.addAll(banco.listarNomesTodasPessoas())
            adapter.notifyDataSetChanged()

            actvNome.text.clear()
            Toast.makeText(
                this,
                getString(R.string.toast_pessoa_adicionada, nome),
                Toast.LENGTH_SHORT,
            ).show()
        }

        btVoltar.setOnClickListener {
            finish()
        }
    }
}