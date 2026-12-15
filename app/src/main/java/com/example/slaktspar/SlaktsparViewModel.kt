package com.example.slaktspar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class SlaktsparUiState(
    val personer: List<SlaktPerson> = emptyList()
) {
    val antalGranskade: Int
        get() = personer.count { it.arGranskad }

    val totaltAntal: Int
        get() = personer.size
}

class SlaktsparViewModel : ViewModel() {

    var uiState by mutableStateOf(SlaktsparUiState())
        private set

    private var nastaId = 1

    fun laggTillPerson(
        namn: String,
        slaktgren: Slaktgren,
        fodelsedatum: String,
        fodelsekalla: String,
        dodsdatum: String,
        dodskalla: String
    ) {
        val rensatNamn = namn.trim()
        if (rensatNamn.isEmpty()) return

        val nyPerson = SlaktPerson(
            id = nastaId,
            namn = rensatNamn,
            slaktgren = slaktgren,
            fodelsedatum = fodelsedatum.trim(),
            fodelsekalla = fodelsekalla.trim(),
            dodsdatum = dodsdatum.trim(),
            dodskalla = dodskalla.trim()
        )
        nastaId++

        uiState = uiState.copy(
            personer = uiState.personer + nyPerson
        )
    }

    fun vaxlaGranskad(id: Int) {
        uiState = uiState.copy(
            personer = uiState.personer.map { person ->
                if (person.id == id) {
                    person.copy(arGranskad = !person.arGranskad)
                } else {
                    person
                }
            }
        )
    }

    fun redigeraPerson(
        id: Int,
        namn: String,
        slaktgren: Slaktgren,
        fodelsedatum: String,
        fodelsekalla: String,
        dodsdatum: String,
        dodskalla: String
    ) {
        val rensatNamn = namn.trim()
        if (rensatNamn.isEmpty()) return

        uiState = uiState.copy(
            personer = uiState.personer.map { person ->
                if (person.id == id) {
                    person.copy(
                        namn = rensatNamn,
                        slaktgren = slaktgren,
                        fodelsedatum = fodelsedatum.trim(),
                        fodelsekalla = fodelsekalla.trim(),
                        dodsdatum = dodsdatum.trim(),
                        dodskalla = dodskalla.trim()
                    )
                } else {
                    person
                }
            }
        )
    }

    fun taBortPerson(id: Int) {
        uiState = uiState.copy(
            personer = uiState.personer.filter { person -> person.id != id }
        )
    }
}
