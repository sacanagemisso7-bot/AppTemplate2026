package com.ifpr.androidapptemplate.model

data class Item(
    var id: String = "",
    var nome: String = "",
    var endereco: String = "",
    var categoria: String = "",
    var quantidade: Int = 0,
    var descricao: String = ""
)
