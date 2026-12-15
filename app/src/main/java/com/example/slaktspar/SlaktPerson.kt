package com.example.slaktspar

enum class Slaktgren(val visningsnamn: String) {
    FADERNET("Fädernet"),
    MODERNET("Mödernet"),
    OVRIGT("Övrigt")
}

data class SlaktPerson(
    val id: Int,
    val namn: String,
    val slaktgren: Slaktgren,
    val fodelsedatum: String = "",
    val fodelsekalla: String = "",
    val dodsdatum: String = "",
    val dodskalla: String = "",
    val arGranskad: Boolean = false
)
