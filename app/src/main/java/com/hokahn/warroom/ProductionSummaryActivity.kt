package com.hokahn.warroom

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ProductionSummaryActivity : AppCompatActivity() {

    private lateinit var tvDetails: TextView
    private lateinit var spinnerNation: Spinner
    private lateinit var nationList: List<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_production_summary)

        GameData.activeGame.currentPhase = GameData.PHASE_PROD_SUMMARY
        GameData.saveGame(this)

        val tvTitle = findViewById<TextView>(R.id.tvSummaryTitle)
        tvTitle.text = "SUMMARY - ROUND ${GameData.activeGame.round}"

        tvDetails = findViewById(R.id.tvSummaryDetails)
        spinnerNation = findViewById(R.id.spinnerNation)

        nationList = GameData.activeGame.nations
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, nationList)
        spinnerNation.adapter = adapter

        spinnerNation.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                showSummaryFor(nationList[pos])
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnNextRound).setOnClickListener {
            GameData.activeGame.pastRounds.add(GameData.activeGame.copy())
            GameData.activeGame.round += 1

            for (nation in GameData.activeGame.nations) {
                val state = GameData.activeGame.getNation(nation)
                state.oilBid = 0
                state.oil = 0; state.iron = 0; state.osr = 0
                state.tradeAction = "No Trade"
                state.purchases.clear()
                state.cgOil = 0; state.cgIron = 0; state.cgOsr = 0
                for (i in 0 until 9) state.movements[i] = Pair("", "")
            }

            GameData.activeGame.currentPhase = GameData.PHASE_ROUND_START
            GameData.saveGame(this)

            Toast.makeText(this, "Round ${GameData.activeGame.round} started!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, RoundStartActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun showSummaryFor(nation: String) {
        val state = GameData.activeGame.getNation(nation)
        val nationEmoji = GameData.getNationEmoji(nation)
        val sb = StringBuilder()

        // Ressourcen berechnen
        var oil = state.oil; var iron = state.iron; var osr = state.osr
        if (state.tradeAction.startsWith("2 🛢️")) { oil -= 2; if(state.tradeAction.contains("3 🔩")) iron+=3 else osr+=5 }
        else if (state.tradeAction.startsWith("3 🔩")) { iron -= 3; if(state.tradeAction.contains("2 🛢️")) oil+=2 else osr+=5 }
        else if (state.tradeAction.startsWith("5 🌾")) { osr -= 5; if(state.tradeAction.contains("2 🛢️")) oil+=2 else iron+=3 }

        oil -= state.cgOil; iron -= state.cgIron; osr -= state.cgOsr

        for ((unit, count) in state.purchases) {
            if (count > 0 && unit != "CG") {
                val costs = GameData.unitCosts[unit]
                if (costs != null) {
                    oil -= costs.first * count
                    iron -= costs.second * count
                    osr -= costs.third * count
                }
            }
        }

        sb.append("$nationEmoji $nation\n\n") // Titel mit Emoji

        sb.append("REMAINING RESOURCES:\n")
        sb.append("$oil 🛢️, $iron 🔩, $osr 🌾\n\n")

        sb.append("TRADE: ${state.tradeAction}\n")
        sb.append("PURCHASES:\n")
        sb.append("----------------\n")

        var hasBuys = false
        for ((unit, count) in state.purchases) {
            if (count > 0) {
                val fullName = GameData.unitNames[unit] ?: unit
                val emoji = if(unit == "CG") "" else GameData.getUnitCategoryEmoji(unit)
                sb.append("• $count x $emoji $fullName\n")
                hasBuys = true
            }
        }
        if (!hasBuys) sb.append("(None)\n")

        if (state.purchases["CG"] ?: 0 > 0) {
            sb.append("\nCG Payment: ${state.cgOil}🛢️ ${state.cgIron}🔩 ${state.cgOsr}🌾")
        }

        tvDetails.text = sb.toString()
    }
}