package com.hokahn.warroom

import android.content.Context
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.io.Serializable

object GameData {

    var activeGame: GameState = GameState()

    const val PHASE_ROUND_START = "ROUND_START"
    const val PHASE_PLANNING = "PLANNING"
    const val PHASE_EXECUTION = "EXECUTION"
    const val PHASE_PRODUCTION = "PRODUCTION"
    const val PHASE_PROD_SUMMARY = "PROD_SUMMARY"

    val scenarioNations = mapOf(
        "Global War" to listOf("Great Britain", "Soviet Union", "United States", "China", "Germany", "Italy", "Japan"),
        "War in Europe" to listOf("Great Britain", "Soviet Union", "United States", "Germany", "Italy"),
        "War in the Pacific" to listOf("Great Britain", "United States", "China", "Japan"),
        "North Africa" to listOf("Great Britain", "United States", "Germany", "Italy"),
        "Eastern Front" to listOf("Soviet Union", "Germany")
    )

    fun getNationEmoji(nation: String): String {
        return when(nation) {
            "Great Britain" -> "🇬🇧"
            "Soviet Union" -> "☭"
            "United States" -> "🇺🇸"
            "China" -> "🇹🇼"
            "Germany" -> "✙"
            "Italy" -> "🇮🇹"
            "Japan" -> "🎌"
            "Neutral" -> "🏳️"
            else -> "🌊"
        }
    }

    fun getUnitCategoryEmoji(unit: String): String {
        return when (unit) {
            "INF", "ART", "ARM" -> "🪖"
            "FTR", "BMR" -> "🪽"
            "SS", "CR", "CV", "BB" -> "⚓"
            "CG" -> "📦"
            else -> "📦"
        }
    }

    fun getTerritoryOwner(input: String): String {
        val code = input.uppercase().trim()
        return when {
            code.startsWith("G") -> "Germany"
            code.startsWith("J") -> "Japan"
            code.startsWith("T") -> "Italy"
            code.startsWith("U") -> "United States"
            code.startsWith("B") -> "Great Britain"
            code.startsWith("R") -> "Soviet Union"
            code.startsWith("C") -> "China"
            code.startsWith("A") -> "Atlantic"
            code.startsWith("P") -> "Pacific"
            code.startsWith("M") -> "Mediterranean"
            code.startsWith("I") -> "Indian Ocean"
            code.startsWith("N") -> "Neutral"
            else -> ""
        }
    }

    fun getCommandType(input: String): String {
        val id = input.toIntOrNull() ?: return ""
        return when (id) {
            in 1..9 -> "⚓ NAVAL"
            in 11..19 -> "🪽 AIR"
            in 20..150 -> "🪖 GROUND"
            else -> "⚠️ ERROR"
        }
    }

    // NEU: Nimmt jetzt die Liste der gestörten Nationen entgegen
    fun getMaxOrders(nation: String, scenario: String, disruptedNations: List<String>): Int {
        var max = 9 // Standard

        // 1. Basis-Regeln
        if (nation == "China" || nation == "Italy") max = 6

        // 2. Szenario-Regeln
        if (scenario == "North Africa") {
            max = 6
        } else if (scenario == "War in Europe" || scenario == "War in the Pacific") {
            if (nation == "United States" || nation == "Great Britain") {
                max = 6
            }
        }

        // 3. Stress: Prüfen, ob DIESE Nation in der Liste ist
        if (disruptedNations.contains(nation)) {
            max -= 3
        }

        return if (max < 0) 0 else max
    }

    val unitNames = mapOf(
        "CG"  to "Civil Goods",
        "INF" to "Infantry",
        "ART" to "Artillery",
        "ARM" to "Armor",
        "FTR" to "Fighter",
        "BMR" to "Bomber",
        "SS"  to "Submarine",
        "CR"  to "Cruiser",
        "CV"  to "Carrier",
        "BB"  to "Battleship"
    )

    val unitCosts = mapOf(
        "INF" to Triple(0, 0, 2),
        "ART" to Triple(0, 2, 1),
        "ARM" to Triple(1, 2, 1),
        "FTR" to Triple(2, 1, 1),
        "BMR" to Triple(2, 2, 1),
        "SS"  to Triple(1, 2, 1),
        "CR"  to Triple(2, 3, 2),
        "CV"  to Triple(4, 3, 3),
        "BB"  to Triple(3, 4, 3)
    )

    fun getCostString(oil: Int, iron: Int, osr: Int): String {
        val sb = StringBuilder()
        if (oil > 0) sb.append("🛢️".repeat(oil) + " ")
        if (iron > 0) sb.append("🔩".repeat(iron) + " ")
        if (osr > 0) sb.append("🌾".repeat(osr))
        return sb.toString().trim()
    }

    fun saveGame(context: Context) {
        try {
            val filename = "game_${activeGame.gameName.replace(" ", "_")}.dat"
            val fileOut = context.openFileOutput(filename, Context.MODE_PRIVATE)
            val out = ObjectOutputStream(fileOut)
            out.writeObject(activeGame)
            out.close()
            fileOut.close()
        } catch (e: Exception) { e.printStackTrace() }
    }

    fun deleteGame(context: Context, gameName: String) {
        try {
            val filename = "game_${gameName.replace(" ", "_")}.dat"
            context.deleteFile(filename)
        } catch (e: Exception) { e.printStackTrace() }
    }

    fun loadGame(context: Context, gameName: String) {
        try {
            val filename = "game_${gameName.replace(" ", "_")}.dat"
            val fileIn = context.openFileInput(filename)
            val inStream = ObjectInputStream(fileIn)
            activeGame = inStream.readObject() as GameState
            inStream.close()
            fileIn.close()
        } catch (e: Exception) { e.printStackTrace() }
    }

    fun getSavedGames(context: Context): List<String> {
        val files = context.fileList()
        return files.filter { it.startsWith("game_") && it.endsWith(".dat") }
            .map { it.removePrefix("game_").removeSuffix(".dat").replace("_", " ") }
    }
}

class GameState : Serializable {
    var gameName: String = "My Game"
    var round: Int = 1
    var scenario: String = "Global War"
    var timerDuration: Int = 0
    var currentPhase: String = GameData.PHASE_ROUND_START
    var remainingMillis: Long = 0

    // NEU: Liste der gestörten Nationen statt globaler Boolean
    var disruptedNations: MutableList<String> = mutableListOf()

    var nations: MutableList<String> = mutableListOf()
    var nationData: MutableMap<String, NationState> = mutableMapOf()
    var pastRounds: MutableList<GameState> = mutableListOf()

    fun getNation(nation: String): NationState {
        return nationData.getOrPut(nation) { NationState() }
    }

    fun copy(): GameState {
        val newState = GameState()
        newState.gameName = gameName
        newState.round = round
        newState.scenario = scenario
        newState.timerDuration = timerDuration
        newState.currentPhase = currentPhase
        newState.remainingMillis = remainingMillis
        // Kopiere die Liste
        newState.disruptedNations.addAll(disruptedNations)

        newState.nations.addAll(nations)
        for ((key, value) in nationData) {
            newState.nationData[key] = value.copy()
        }
        return newState
    }
}

class NationState : Serializable {
    var oilBid: Int = 0
    var oil: Int = 0
    var iron: Int = 0
    var osr: Int = 0
    val movements = MutableList(9) { Pair("", "") }
    var purchases: MutableMap<String, Int> = mutableMapOf()
    var tradeAction: String = "No Trade"
    var cgOil: Int = 0
    var cgIron: Int = 0
    var cgOsr: Int = 0

    fun copy(): NationState {
        val newNation = NationState()
        newNation.oilBid = oilBid
        newNation.oil = oil
        newNation.iron = iron
        newNation.osr = osr
        newNation.tradeAction = tradeAction
        newNation.cgOil = cgOil
        newNation.cgIron = cgIron
        newNation.cgOsr = cgOsr
        for (i in movements.indices) { newNation.movements[i] = movements[i].copy() }
        newNation.purchases.putAll(purchases)
        return newNation
    }
}