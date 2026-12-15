package com.example.divideai.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.divideai.entity.Despesa
import com.example.divideai.entity.Pessoa

class DatabaseHandler(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "divideai.db"
        private const val DATABASE_VERSION = 2
    }

    override fun onCreate(db: SQLiteDatabase) {
        val sqlTodasPessoas = """
            CREATE TABLE IF NOT EXISTS todasAsPessoas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT UNIQUE
            )
        """.trimIndent()

        val sqlPessoaParaRatear = """
            CREATE TABLE IF NOT EXISTS pessoaParaRatear (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT
            )
        """.trimIndent()

        val sqlDespesas = """
            CREATE TABLE IF NOT EXISTS Despesas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                valor REAL NOT NULL,
                compartilhada INTEGER NOT NULL,
                pessoa_nome TEXT
            )
        """.trimIndent()

        db.execSQL(sqlTodasPessoas)
        db.execSQL(sqlPessoaParaRatear)
        db.execSQL(sqlDespesas)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS Despesas")
        db.execSQL("DROP TABLE IF EXISTS pessoaParaRatear")
        db.execSQL("DROP TABLE IF EXISTS todasAsPessoas")
        onCreate(db)
    }

    fun inserirTodasAsPessoas(pessoa: Pessoa): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("nome", pessoa.nome.trim())
        }
        return db.insert("todasAsPessoas", null, values)
    }

    fun inserirPessoaParaRatear(pessoa: Pessoa): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("nome", pessoa.nome.trim())
        }
        return db.insert("pessoaParaRatear", null, values)
    }

    fun inserirDespesa(despesa: Despesa): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("valor", despesa.valor)
            put("compartilhada", if (despesa.compartilhada) 1 else 0)
            put("pessoa_nome", despesa.pessoaNome)
        }
        return db.insert("Despesas", null, values)
    }

    fun listarNomesTodasPessoas(): List<String> {
        val nomes = mutableListOf<String>()
        val db = readableDatabase
        db.rawQuery("SELECT nome FROM todasAsPessoas ORDER BY nome ASC", null).use { cursor ->
            val nomeIndex = cursor.getColumnIndexOrThrow("nome")
            while (cursor.moveToNext()) {
                val nome = cursor.getString(nomeIndex)
                if (!nome.isNullOrBlank()) {
                    nomes.add(nome)
                }
            }
        }
        return nomes
    }

    fun limparPessoaParaRatear(): Int {
        val db = writableDatabase
        return db.delete("pessoaParaRatear", null, null)
    }

    fun limparDespesas(): Int {
        val db = writableDatabase
        return db.delete("Despesas", null, null)
    }

    fun buscarPessoasParaRatear(): List<String> {
        val nomes = mutableListOf<String>()
        val db = readableDatabase
        db.rawQuery("SELECT nome FROM pessoaParaRatear ORDER BY nome ASC", null).use { cursor ->
            val nomeIndex = cursor.getColumnIndexOrThrow("nome")
            while (cursor.moveToNext()) {
                val nome = cursor.getString(nomeIndex)
                if (!nome.isNullOrBlank()) {
                    nomes.add(nome)
                }
            }
        }
        return nomes
    }

    fun buscarDespesas(): List<Despesa> {
        val despesas = mutableListOf<Despesa>()
        val db = readableDatabase
        db.rawQuery(
            "SELECT id, valor, compartilhada, pessoa_nome FROM Despesas ORDER BY id ASC",
            null
        ).use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow("id")
            val valorIndex = cursor.getColumnIndexOrThrow("valor")
            val compartilhadaIndex = cursor.getColumnIndexOrThrow("compartilhada")
            val pessoaNomeIndex = cursor.getColumnIndexOrThrow("pessoa_nome")
            while (cursor.moveToNext()) {
                despesas.add(
                    Despesa(
                        id = cursor.getLong(idIndex),
                        valor = cursor.getDouble(valorIndex),
                        compartilhada = cursor.getInt(compartilhadaIndex) == 1,
                        pessoaNome = if (cursor.isNull(pessoaNomeIndex)) {
                            null
                        } else {
                            cursor.getString(pessoaNomeIndex)
                        }
                    )
                )
            }
        }
        return despesas
    }
}
