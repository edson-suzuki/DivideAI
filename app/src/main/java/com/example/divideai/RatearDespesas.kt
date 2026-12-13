package com.example.divideai

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.divideai.database.DatabaseHandler
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

class RatearDespesas : AppCompatActivity() {

    private lateinit var banco: DatabaseHandler
    private lateinit var lvResultadoRateio: ListView
    private lateinit var tvResumoTotal: TextView
    private lateinit var tvInfoArredondamento: TextView
    private lateinit var btVoltar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContentView(R.layout.activity_ratear_despesas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)
        lvResultadoRateio = findViewById(R.id.lvResultadoRateio)
        tvResumoTotal = findViewById(R.id.tvResumoTotal)
        tvInfoArredondamento = findViewById(R.id.tvInfoArredondamento)
        btVoltar = findViewById(R.id.btVoltar)

        btVoltar.setOnClickListener {
            finish()
        }

        exibirRateio()
    }

    private fun paraCentavos(valor: Double): Long {
        return BigDecimal.valueOf(valor)
            .movePointRight(2)
            .setScale(0, RoundingMode.HALF_UP)
            .toLong()
    }

    private fun centavosParaMoeda(centavos: Long, formatoMoeda: NumberFormat): String {
        return formatoMoeda.format(centavos / 100.0)
    }

    private fun exibirRateio() {
        val pessoas = banco.buscarPessoasParaRatear()
        val despesas = banco.buscarDespesas()

        if (pessoas.isEmpty()) {
            tvResumoTotal.visibility = View.GONE
            tvInfoArredondamento.visibility = View.GONE
            val adapterVazio = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                listOf(getString(R.string.nenhuma_pessoa_cadastrada)),
            )
            lvResultadoRateio.adapter = adapterVazio
            return
        }

        val totalCompartilhadoCentavos = despesas
            .filter { it.compartilhada }
            .sumOf { despesa -> paraCentavos(despesa.valor) }

        val cotaCompartilhadaCentavos = BigDecimal(totalCompartilhadoCentavos)
            .divide(BigDecimal(pessoas.size), 0, RoundingMode.HALF_UP)
            .toLong()

        // Inicializa cada pessoa com a parcela compartilhada já arredondada em centavos
        val totaisPorPessoaCentavos = linkedMapOf<String, Long>()
        for (pessoa in pessoas) {
            totaisPorPessoaCentavos[pessoa] = cotaCompartilhadaCentavos
        }

        // Adiciona as despesas específicas de cada pessoa
        var totalEspecificasCentavos = 0L
        for ((_, valor, compartilhada, pessoaNome) in despesas) {
            if ((!compartilhada) && (pessoaNome != null)) {
                val valorCentavos = paraCentavos(valor)
                totalEspecificasCentavos += valorCentavos
                val saldoAtual = totaisPorPessoaCentavos[pessoaNome] ?: 0L
                totaisPorPessoaCentavos[pessoaNome] = saldoAtual + valorCentavos
            }
        }

        val totalGeralDespesasCentavos = totalCompartilhadoCentavos + totalEspecificasCentavos
        val somaAntesAjusteCentavos = totaisPorPessoaCentavos.values.sum()
        val diferencaCentavos = totalGeralDespesasCentavos - somaAntesAjusteCentavos

        val formatoMoeda = NumberFormat.getCurrencyInstance(Locale.getDefault())

        var pessoaAjustada: String? = null
        if (diferencaCentavos != 0L) {
            val maiorEntrada = totaisPorPessoaCentavos.maxByOrNull { it.value }
            if ((maiorEntrada != null) && ((maiorEntrada.value + diferencaCentavos) >= 0L)) {
                totaisPorPessoaCentavos[maiorEntrada.key] = maiorEntrada.value + diferencaCentavos
                pessoaAjustada = maiorEntrada.key
            } else {
                // Caso extremo (ex.: valor muito pequeno dividido por muitas pessoas): distribui 1 centavo por vez
                var restante = diferencaCentavos
                val passo = if (restante > 0L) 1L else -1L
                val ordenados = totaisPorPessoaCentavos.entries.sortedByDescending { it.value }
                while (restante != 0L) {
                    var alterou = false
                    for ((chave, _) in ordenados) {
                        if (restante == 0L) break
                        val atual = totaisPorPessoaCentavos[chave] ?: 0L
                        if ((atual + passo) >= 0L) {
                            totaisPorPessoaCentavos[chave] = atual + passo
                            restante -= passo
                            alterou = true
                        }
                    }
                    if (!alterou) break
                }
            }
        }

        tvResumoTotal.visibility = View.VISIBLE
        tvResumoTotal.text = getString(
            R.string.resumo_total_despesas,
            centavosParaMoeda(totalGeralDespesasCentavos, formatoMoeda),
        )

        if (diferencaCentavos != 0L) {
            val sinal = if (diferencaCentavos > 0L) "+" else "-"
            val valorDiferenca = centavosParaMoeda(abs(diferencaCentavos), formatoMoeda)
            val detalhePessoa = pessoaAjustada ?: getString(R.string.maiores_valores_detalhe)
            tvInfoArredondamento.visibility = View.VISIBLE
            tvInfoArredondamento.text = getString(
                R.string.info_arredondamento,
                "$sinal$valorDiferenca",
                detalhePessoa,
            )
        } else {
            tvInfoArredondamento.visibility = View.GONE
        }

        val linhasFormatadas = totaisPorPessoaCentavos.map { (nome, centavos) ->
            "$nome - ${centavosParaMoeda(centavos, formatoMoeda)}"
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            linhasFormatadas,
        )
        lvResultadoRateio.adapter = adapter
    }
}