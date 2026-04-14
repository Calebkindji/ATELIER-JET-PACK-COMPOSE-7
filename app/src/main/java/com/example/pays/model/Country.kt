package com.example.pays.model

import com.google.gson.annotations.SerializedName

data class Country(
    val name: Name,
    val flags: Flag,
    val capital: List<String>?,
    val population: Long,
    @SerializedName("continents")
    val continents: List<String>,
    val cca2: String // Country code
)

data class Flag(
    val png: String
)

data class Name(
    val common: String
)
