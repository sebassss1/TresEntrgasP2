package com.jordi.tresentregasparte1

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.serialization.json.Json
import java.io.File

enum class Screen {
    LOGIN, COMPETITION, ATHLETES, REFEREES, POULES, RESULTS, RANKING
}

private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
private val dataFile = File("competition_data.json")

fun saveState(state: AppState) {
    try {
        dataFile.writeText(json.encodeToString(state))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun loadState(): AppState {
    return try {
        if (dataFile.exists()) {
            json.decodeFromString<AppState>(dataFile.readText())
        } else {
            AppState()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        AppState()
    }
}

@Composable
fun App() {
    var currentScreen by remember { mutableStateOf(Screen.LOGIN) }
    var isAuthenticated by remember { mutableStateOf(false) }
    
    // Global State
    var state by remember { mutableStateOf(loadState()) }

    // Auto-save whenever state changes
    LaunchedEffect(state) {
        saveState(state)
    }

    MaterialTheme {
        if (!isAuthenticated) {
            AuthScreen { 
                isAuthenticated = true 
                currentScreen = Screen.COMPETITION
            }
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    NavigationRailItem(
                        icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Competición") },
                        label = { Text("Competición") },
                        selected = currentScreen == Screen.COMPETITION,
                        onClick = { currentScreen = Screen.COMPETITION }
                    )
                    NavigationRailItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = "Tiradores") },
                        label = { Text("Tiradores") },
                        selected = currentScreen == Screen.ATHLETES,
                        onClick = { currentScreen = Screen.ATHLETES }
                    )
                    NavigationRailItem(
                        icon = { Icon(Icons.Default.Gavel, contentDescription = "Árbitros") },
                        label = { Text("Árbitros") },
                        selected = currentScreen == Screen.REFEREES,
                        onClick = { currentScreen = Screen.REFEREES }
                    )
                    NavigationRailItem(
                        icon = { Icon(Icons.Default.Groups, contentDescription = "Poules") },
                        label = { Text("Poules") },
                        selected = currentScreen == Screen.POULES,
                        onClick = { currentScreen = Screen.POULES }
                    )
                    NavigationRailItem(
                        icon = { Icon(Icons.Default.EditNote, contentDescription = "Resultados") },
                        label = { Text("Resultados") },
                        selected = currentScreen == Screen.RESULTS,
                        onClick = { currentScreen = Screen.RESULTS }
                    )
                    NavigationRailItem(
                        icon = { Icon(Icons.Default.FormatListNumbered, contentDescription = "Clasificación") },
                        label = { Text("Clasificación") },
                        selected = currentScreen == Screen.RANKING,
                        onClick = { currentScreen = Screen.RANKING }
                    )
                    Spacer(Modifier.weight(1f))
                    NavigationRailItem(
                        icon = { Icon(Icons.Default.Logout, contentDescription = "Salir") },
                        label = { Text("Salir") },
                        selected = false,
                        onClick = { isAuthenticated = false; currentScreen = Screen.LOGIN }
                    )
                }

                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    when (currentScreen) {
                        Screen.COMPETITION -> CompetitionScreen(state.competition) { 
                            state = state.copy(competition = it) 
                        }
                        Screen.ATHLETES -> AthletesScreen(state.athletes) { 
                            state = state.copy(athletes = it) 
                        }
                        Screen.REFEREES -> RefereesScreen(state.referees) { 
                            state = state.copy(referees = it) 
                        }
                        Screen.POULES -> PoulesScreen(state.athletes, state.referees, state.poules) { 
                            state = state.copy(poules = it) 
                        }
                        Screen.RESULTS -> ResultsScreen(state.poules) { 
                            state = state.copy(poules = it) 
                        }
                        Screen.RANKING -> RankingScreen(state.athletes, state.poules)
                        else -> {}
                    }
                }
            }
        }
    }
}

@Composable
fun AuthScreen(onLoginSuccess: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(modifier = Modifier.width(400.dp).padding(16.dp)) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Acceso al Sistema", style = MaterialTheme.typography.headlineMedium)
                
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; error = false },
                    label = { Text("Usuario") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = false },
                    label = { Text("Contraseña") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )

                if (error) {
                    Text("Usuario o contraseña incorrectos", color = MaterialTheme.colorScheme.error)
                }

                Button(
                    onClick = {
                        if (username == "admin" && password == "admin") {
                            onLoginSuccess()
                        } else {
                            error = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Entrar")
                }
            }
        }
    }
}

@Composable
fun CompetitionScreen(competition: Competition?, onSave: (Competition) -> Unit) {
    var name by remember { mutableStateOf(competition?.name ?: "") }
    var organizer by remember { mutableStateOf(competition?.organizer ?: "") }
    var date by remember { mutableStateOf(competition?.date ?: "") }
    var location by remember { mutableStateOf(competition?.location ?: "") }
    var weapon by remember { mutableStateOf(competition?.weapon ?: Weapon.ESPADA) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Configuración de la Competición", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = organizer, onValueChange = { organizer = it }, label = { Text("Entidad Organizadora") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Fecha") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Lugar") }, modifier = Modifier.fillMaxWidth())
        
        Text("Arma Principal:", style = MaterialTheme.typography.titleMedium)
        Row {
            Weapon.entries.forEach { w ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { weapon = w }.padding(end = 16.dp)) {
                    RadioButton(selected = weapon == w, onClick = { weapon = w })
                    Text(w.name)
                }
            }
        }
        
        Button(
            onClick = { onSave(Competition(name = name, organizer = organizer, date = date, location = location, weapon = weapon)) },
            enabled = name.isNotBlank() && organizer.isNotBlank()
        ) {
            Text("Guardar Cambios")
        }
    }
}

@Composable
fun AthletesScreen(athletes: List<Athlete>, onUpdate: (List<Athlete>) -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var club by remember { mutableStateOf("") }
    var fedId by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var weapon by remember { mutableStateOf(Weapon.ESPADA) }

    Column {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Gestión de Tiradores (${athletes.size})", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = { showDialog = true }) { 
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Añadir") 
            }
        }
        
        HorizontalDivider(Modifier.padding(vertical = 8.dp))

        LazyColumn {
            items(athletes, key = { it.id }) { athlete ->
                ListItem(
                    headlineContent = { Text(athlete.name) },
                    supportingContent = { Text("${athlete.club} • Edad: ${athlete.age} • Arma: ${athlete.weapon} • ID: ${athlete.federationId}") },
                    trailingContent = {
                        IconButton(onClick = { onUpdate(athletes.filter { it.id != athlete.id }) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                )
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Nuevo Tirador") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre Completo") })
                    OutlinedTextField(value = club, onValueChange = { club = it }, label = { Text("Club") })
                    OutlinedTextField(value = fedId, onValueChange = { fedId = it }, label = { Text("ID Federación") })
                    OutlinedTextField(value = age, onValueChange = { if (it.all { char -> char.isDigit() }) age = it }, label = { Text("Edad") })
                    
                    Text("Arma:", style = MaterialTheme.typography.labelLarge)
                    Row {
                        Weapon.entries.forEach { w ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { weapon = w }.padding(end = 8.dp)) {
                                RadioButton(selected = weapon == w, onClick = { weapon = w })
                                Text(w.name, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdate(athletes + Athlete(
                            name = name, 
                            club = club, 
                            federationId = fedId,
                            age = age.toIntOrNull() ?: 0,
                            weapon = weapon
                        ))
                        showDialog = false
                        name = ""; club = ""; fedId = ""; age = ""; weapon = Weapon.ESPADA
                    },
                    enabled = name.isNotBlank() && club.isNotBlank() && fedId.isNotBlank() && age.isNotBlank()
                ) { Text("Añadir") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun RefereesScreen(referees: List<Referee>, onUpdate: (List<Referee>) -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var fedId by remember { mutableStateOf("") }
    var selectedWeapons by remember { mutableStateOf(setOf<Weapon>()) }

    Column {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Gestión de Árbitros/Usuarios", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = { showDialog = true }) { 
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Añadir") 
            }
        }
        
        HorizontalDivider(Modifier.padding(vertical = 8.dp))

        LazyColumn {
            items(referees, key = { it.id }) { referee ->
                ListItem(
                    headlineContent = { Text(referee.name) },
                    supportingContent = { Text("ID: ${referee.federationId} • Especialidades: ${referee.specialties.joinToString()}") },
                    trailingContent = {
                        IconButton(onClick = { onUpdate(referees.filter { it.id != referee.id }) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                )
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Nuevo Árbitro") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
                    OutlinedTextField(value = fedId, onValueChange = { fedId = it }, label = { Text("ID Federación") })
                    Text("Especialidades:", style = MaterialTheme.typography.labelLarge)
                    Row {
                        Weapon.entries.forEach { w ->
                            FilterChip(
                                selected = selectedWeapons.contains(w),
                                onClick = {
                                    selectedWeapons = if (selectedWeapons.contains(w)) selectedWeapons - w else selectedWeapons + w
                                },
                                label = { Text(w.name) },
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdate(referees + Referee(name = name, federationId = fedId, specialties = selectedWeapons.toList()))
                        showDialog = false
                        name = ""; fedId = ""; selectedWeapons = emptySet()
                    },
                    enabled = name.isNotBlank() && fedId.isNotBlank() && selectedWeapons.isNotEmpty()
                ) { Text("Añadir") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun PoulesScreen(athletes: List<Athlete>, referees: List<Referee>, poules: List<Poule>, onUpdate: (List<Poule>) -> Unit) {
    Column {
        Text("Generación de Poules", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        
        if (athletes.size < 3) {
            Text("Se necesitan al menos 3 tiradores para generar una poule.", color = MaterialTheme.colorScheme.error)
        } else {
            Button(onClick = {
                val matches = mutableListOf<Match>()
                for (i in athletes.indices) {
                    for (j in i + 1 until athletes.size) {
                        matches.add(Match(
                            refereeId = referees.firstOrNull()?.id, 
                            athlete1 = athletes[i], 
                            athlete2 = athletes[j]
                        ))
                    }
                }
                onUpdate(poules + Poule(matches = matches, refereeIds = referees.take(1).map { it.id }, piste = "Pista ${poules.size + 1}"))
            }) {
                Text("Generar Nueva Poule Automática")
            }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(poules, key = { it.id }) { poule ->
                Card(modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Poule - ${poule.piste}", style = MaterialTheme.typography.titleLarge)
                            Text("Tiradores: ${athletes.size} • Asaltos: ${poule.matches.size}")
                        }
                        IconButton(onClick = { onUpdate(poules - poule) }) {
                            Icon(Icons.Default.Delete, "Borrar Poule")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResultsScreen(poules: List<Poule>, onUpdate: (List<Poule>) -> Unit) {
    Column {
        Text("Introducción de Resultados", style = MaterialTheme.typography.headlineMedium)
        if (poules.isEmpty()) {
            Text("No hay poules generadas todavía.", modifier = Modifier.padding(top = 16.dp))
        }
        
        LazyColumn {
            poules.forEach { poule ->
                item(key = "header_${poule.id}") {
                    Text(poule.piste, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp))
                }
                items(poule.matches, key = { it.id }) { match ->
                    Card(modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                            Text(match.athlete1.name, modifier = Modifier.weight(1f))
                            
                            // Campo para score1
                            var text1 by remember(match.id, match.score1, match.finished) { 
                                mutableStateOf(if (!match.finished && match.score1 == 0) "" else match.score1.toString()) 
                            }
                            OutlinedTextField(
                                value = text1,
                                onValueChange = { 
                                    if (it.all { char -> char.isDigit() }) {
                                        val newScore = it.toIntOrNull() ?: 0
                                        if (newScore <= 15) {
                                            text1 = it
                                            match.score1 = newScore
                                            match.finished = true
                                            onUpdate(poules.toList())
                                        }
                                    }
                                },
                                modifier = Modifier.width(70.dp),
                                singleLine = true
                            )
                            
                            Text(" - ", modifier = Modifier.padding(horizontal = 8.dp))
                            
                            // Campo para score2
                            var text2 by remember(match.id, match.score2, match.finished) { 
                                mutableStateOf(if (!match.finished && match.score2 == 0) "" else match.score2.toString()) 
                            }
                            OutlinedTextField(
                                value = text2,
                                onValueChange = { 
                                    if (it.all { char -> char.isDigit() }) {
                                        val newScore = it.toIntOrNull() ?: 0
                                        if (newScore <= 15) {
                                            text2 = it
                                            match.score2 = newScore
                                            match.finished = true
                                            onUpdate(poules.toList())
                                        }
                                    }
                                },
                                modifier = Modifier.width(70.dp),
                                singleLine = true
                            )

                            Text(match.athlete2.name, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RankingScreen(athletes: List<Athlete>, poules: List<Poule>) {
    val ranking = athletes.map { athlete ->
        var victories = 0
        var touchesGiven = 0
        var touchesReceived = 0
        poules.forEach { poule ->
            poule.matches.forEach { match ->
                if (match.athlete1.id == athlete.id) {
                    touchesGiven += match.score1
                    touchesReceived += match.score2
                    if (match.score1 > match.score2) victories++
                } else if (match.athlete2.id == athlete.id) {
                    touchesGiven += match.score2
                    touchesReceived += match.score1
                    if (match.score2 > match.score1) victories++
                }
            }
        }
        RankingEntry(athlete, victories, touchesGiven, touchesReceived)
    }.sortedByDescending { it.victories * 1000 + it.indicator }

    Column {
        Text("Clasificación General", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        
        Surface(tonalElevation = 2.dp, shape = MaterialTheme.shapes.medium) {
            Column {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("#", modifier = Modifier.width(30.dp), style = MaterialTheme.typography.labelLarge)
                    Text("Tirador", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                    Text("V", modifier = Modifier.width(40.dp), style = MaterialTheme.typography.labelLarge)
                    Text("TD", modifier = Modifier.width(40.dp), style = MaterialTheme.typography.labelLarge)
                    Text("TR", modifier = Modifier.width(40.dp), style = MaterialTheme.typography.labelLarge)
                    Text("Ind", modifier = Modifier.width(40.dp), style = MaterialTheme.typography.labelLarge)
                }
                HorizontalDivider()
                LazyColumn {
                    itemsIndexed(ranking) { index, entry ->
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${index + 1}", modifier = Modifier.width(30.dp))
                            Text(entry.athlete.name, modifier = Modifier.weight(1f))
                            Text("${entry.victories}", modifier = Modifier.width(40.dp))
                            Text("${entry.touchesGiven}", modifier = Modifier.width(40.dp))
                            Text("${entry.touchesReceived}", modifier = Modifier.width(40.dp))
                            Text("${entry.indicator}", modifier = Modifier.width(40.dp), color = if (entry.indicator >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                        }
                        if (index < ranking.size - 1) HorizontalDivider()
                    }
                }
            }
        }
    }
}
