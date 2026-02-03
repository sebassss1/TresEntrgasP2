package com.jordi.tresentregasparte1

import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
enum class Weapon { ESPADA, FLORETE, SABLE }

@Serializable
data class Competition(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val organizer: String,
    val date: String,
    val location: String,
    val weapon: Weapon
)

@Serializable
data class Athlete(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val club: String,
    val federationId: String,
    val age: Int = 0,
    val weapon: Weapon = Weapon.ESPADA
)

@Serializable
data class Referee(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val federationId: String,
    val specialties: List<Weapon>
)

@Serializable
data class Match(
    val id: String = UUID.randomUUID().toString(),
    val refereeId: String? = null,
    val athlete1: Athlete,
    val athlete2: Athlete,
    var score1: Int = 0,
    var score2: Int = 0,
    var finished: Boolean = false
)

@Serializable
data class Poule(
    val id: String = UUID.randomUUID().toString(),
    val matches: List<Match>,
    val refereeIds: List<String>,
    val piste: String
)

@Serializable
data class RankingEntry(
    val athlete: Athlete,
    val victories: Int,
    val touchesGiven: Int,
    val touchesReceived: Int
) {
    val indicator: Int get() = touchesGiven - touchesReceived
}

@Serializable
data class AppState(
    val competition: Competition? = null,
    val athletes: List<Athlete> = emptyList(),
    val referees: List<Referee> = emptyList(),
    val poules: List<Poule> = emptyList()
)
