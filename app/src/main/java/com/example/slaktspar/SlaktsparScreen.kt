package com.example.slaktspar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlaktsparScreen(
    viewModel: SlaktsparViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    val uriHandler = LocalUriHandler.current

    var namn by remember { mutableStateOf("") }
    var valdGren by remember { mutableStateOf(Slaktgren.FADERNET) }
    var fodelsedatum by remember { mutableStateOf("") }
    var fodelsekalla by remember { mutableStateOf("") }
    var dodsdatum by remember { mutableStateOf("") }
    var dodskalla by remember { mutableStateOf("") }
    var visaNamnfel by remember { mutableStateOf(false) }

    var personAttRedigera by remember { mutableStateOf<SlaktPerson?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Släktspår") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PersonFormular(
                    namn = namn,
                    onNamnChange = {
                        namn = it
                        if (visaNamnfel && it.isNotBlank()) {
                            visaNamnfel = false
                        }
                    },
                    visaNamnfel = visaNamnfel,
                    valdGren = valdGren,
                    onValdGrenChange = { valdGren = it },
                    fodelsedatum = fodelsedatum,
                    onFodelsedatumChange = { fodelsedatum = it },
                    fodelsekalla = fodelsekalla,
                    onFodelsekallaChange = { fodelsekalla = it },
                    dodsdatum = dodsdatum,
                    onDodsdatumChange = { dodsdatum = it },
                    dodskalla = dodskalla,
                    onDodskallaChange = { dodskalla = it },
                    onLaggTill = {
                        if (namn.isBlank()) {
                            visaNamnfel = true
                        } else {
                            viewModel.laggTillPerson(
                                namn = namn,
                                slaktgren = valdGren,
                                fodelsedatum = fodelsedatum,
                                fodelsekalla = fodelsekalla,
                                dodsdatum = dodsdatum,
                                dodskalla = dodskalla
                            )
                            namn = ""
                            fodelsedatum = ""
                            fodelsekalla = ""
                            dodsdatum = ""
                            dodskalla = ""
                            visaNamnfel = false
                        }
                    }
                )
            }

            item {
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${uiState.antalGranskade} av ${uiState.totaltAntal} granskade",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (uiState.personer.isEmpty()) {
                item {
                    Text(
                        text = "Inga personer tillagda ännu. Fyll i namn och släktgren ovan för att börja.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            } else {
                items(
                    items = uiState.personer,
                    key = { person -> person.id }
                ) { person ->
                    PersonRad(
                        person = person,
                        onVaxlaGranskad = { id -> viewModel.vaxlaGranskad(id) },
                        onRedigera = { personAttRedigera = person },
                        onTaBort = { id -> viewModel.taBortPerson(id) },
                        onOppnaKalla = { lank ->
                            val url = if (lank.startsWith("http://") || lank.startsWith("https://")) {
                                lank
                            } else {
                                "https://$lank"
                            }
                            runCatching { uriHandler.openUri(url) }
                        }
                    )
                }
            }
        }
    }

    personAttRedigera?.let { person ->
        RedigeraPersonDialog(
            person = person,
            onAvbryt = { personAttRedigera = null },
            onSpara = { nyttNamn, nyGren, nyttFodelsedatum, nyFodelsekalla, nyttDodsdatum, nyDodskalla ->
                viewModel.redigeraPerson(
                    id = person.id,
                    namn = nyttNamn,
                    slaktgren = nyGren,
                    fodelsedatum = nyttFodelsedatum,
                    fodelsekalla = nyFodelsekalla,
                    dodsdatum = nyttDodsdatum,
                    dodskalla = nyDodskalla
                )
                personAttRedigera = null
            }
        )
    }
}

@Composable
private fun PersonFormular(
    namn: String,
    onNamnChange: (String) -> Unit,
    visaNamnfel: Boolean,
    valdGren: Slaktgren,
    onValdGrenChange: (Slaktgren) -> Unit,
    fodelsedatum: String,
    onFodelsedatumChange: (String) -> Unit,
    fodelsekalla: String,
    onFodelsekallaChange: (String) -> Unit,
    dodsdatum: String,
    onDodsdatumChange: (String) -> Unit,
    dodskalla: String,
    onDodskallaChange: (String) -> Unit,
    onLaggTill: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = namn,
            onValueChange = onNamnChange,
            label = { Text("Namn *") },
            isError = visaNamnfel,
            supportingText = if (visaNamnfel) {
                { Text("Ange ett namn") }
            } else {
                null
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Slaktgren.entries.forEach { gren ->
                FilterChip(
                    selected = valdGren == gren,
                    onClick = { onValdGrenChange(gren) },
                    label = { Text(gren.visningsnamn) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = fodelsedatum,
                onValueChange = onFodelsedatumChange,
                label = { Text("Född") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = fodelsekalla,
                onValueChange = onFodelsekallaChange,
                label = { Text("Födelsekälla (URL)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = dodsdatum,
                onValueChange = onDodsdatumChange,
                label = { Text("Död") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = dodskalla,
                onValueChange = onDodskallaChange,
                label = { Text("Dödskälla (URL)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = onLaggTill,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Lägg till person")
        }
    }
}

@Composable
private fun PersonRad(
    person: SlaktPerson,
    onVaxlaGranskad: (Int) -> Unit,
    onRedigera: () -> Unit,
    onTaBort: (Int) -> Unit,
    onOppnaKalla: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = person.arGranskad,
                    onCheckedChange = { onVaxlaGranskad(person.id) }
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = person.namn,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (person.arGranskad) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        }
                    )
                    Text(
                        text = person.slaktgren.visningsnamn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            DatumMedKallaRad(
                etikett = "Född",
                datum = person.fodelsedatum,
                kalla = person.fodelsekalla,
                onOppnaKalla = onOppnaKalla
            )
            DatumMedKallaRad(
                etikett = "Död",
                datum = person.dodsdatum,
                kalla = person.dodskalla,
                onOppnaKalla = onOppnaKalla
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onRedigera) {
                    Text("Redigera")
                }
                TextButton(onClick = { onTaBort(person.id) }) {
                    Text("Ta bort")
                }
            }
        }
    }
}

@Composable
private fun DatumMedKallaRad(
    etikett: String,
    datum: String,
    kalla: String,
    onOppnaKalla: (String) -> Unit
) {
    val visatDatum = datum.ifBlank { "Okänt" }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$etikett: $visatDatum",
            style = MaterialTheme.typography.bodyMedium
        )
        if (kalla.isNotBlank()) {
            TextButton(onClick = { onOppnaKalla(kalla) }) {
                Text("Källa")
            }
        }
    }
}

@Composable
private fun RedigeraPersonDialog(
    person: SlaktPerson,
    onAvbryt: () -> Unit,
    onSpara: (String, Slaktgren, String, String, String, String) -> Unit
) {
    var namn by remember(person.id) { mutableStateOf(person.namn) }
    var valdGren by remember(person.id) { mutableStateOf(person.slaktgren) }
    var fodelsedatum by remember(person.id) { mutableStateOf(person.fodelsedatum) }
    var fodelsekalla by remember(person.id) { mutableStateOf(person.fodelsekalla) }
    var dodsdatum by remember(person.id) { mutableStateOf(person.dodsdatum) }
    var dodskalla by remember(person.id) { mutableStateOf(person.dodskalla) }
    var visaNamnfel by remember(person.id) { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onAvbryt,
        title = { Text("Redigera person") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = namn,
                    onValueChange = {
                        namn = it
                        if (visaNamnfel && it.isNotBlank()) {
                            visaNamnfel = false
                        }
                    },
                    label = { Text("Namn *") },
                    isError = visaNamnfel,
                    supportingText = if (visaNamnfel) {
                        { Text("Ange ett namn") }
                    } else {
                        null
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Slaktgren.entries.forEach { gren ->
                        FilterChip(
                            selected = valdGren == gren,
                            onClick = { valdGren = gren },
                            label = { Text(gren.visningsnamn) }
                        )
                    }
                }

                OutlinedTextField(
                    value = fodelsedatum,
                    onValueChange = { fodelsedatum = it },
                    label = { Text("Född") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fodelsekalla,
                    onValueChange = { fodelsekalla = it },
                    label = { Text("Födelsekälla (URL)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dodsdatum,
                    onValueChange = { dodsdatum = it },
                    label = { Text("Död") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dodskalla,
                    onValueChange = { dodskalla = it },
                    label = { Text("Dödskälla (URL)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (namn.isBlank()) {
                        visaNamnfel = true
                    } else {
                        onSpara(
                            namn,
                            valdGren,
                            fodelsedatum,
                            fodelsekalla,
                            dodsdatum,
                            dodskalla
                        )
                    }
                }
            ) {
                Text("Spara")
            }
        },
        dismissButton = {
            TextButton(onClick = onAvbryt) {
                Text("Avbryt")
            }
        }
    )
}
