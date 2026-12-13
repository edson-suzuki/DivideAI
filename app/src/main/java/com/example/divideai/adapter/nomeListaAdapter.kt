package com.example.divideai.adapter

import android.content.Context
import android.widget.ArrayAdapter

class NomeListaAdapter(
    context: Context,
    nomes: MutableList<String>
) : ArrayAdapter<String>(
    context,
    android.R.layout.simple_dropdown_item_1line,
    nomes
)