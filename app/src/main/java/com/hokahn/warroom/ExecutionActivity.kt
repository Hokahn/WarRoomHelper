package com.hokahn.warroom

import android.content.Intent
import android.os.Bundle
import android.text.Html
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ExecutionActivity : AppCompatActivity() {

    private lateinit var tvDetails: TextView
    private lateinit var spinnerNation: Spinner
    private lateinit var nationList: List<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_execution)

        GameData.activeGame.currentPhase = GameData.PHASE_EXECUTION
        GameData.saveGame(this)

        val tvTitle = findViewById<TextView>(R.id.tvExecutionTitle)
        tvTitle.text = "EXECUTION - ROUND ${GameData.activeGame.round}"

        tvDetails = findViewById(R.id.tvExecutionDetails)
        spinnerNation = findViewById(R.id.spinnerNation)

        nationList = GameData.activeGame.nations
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, nationList)
        spinnerNation.adapter = adapter

        spinnerNation.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {
                showExecutionFor(nationList[pos])
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        findViewById<Button>(R.id.btnExit).setOnClickListener {
            GameData.saveGame(this)
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnProduction).setOnClickListener {
            val minutes = GameData.activeGame.timerDuration
            if (minutes > 0) {
                GameData.activeGame.remainingMillis = minutes * 60 * 1000L
            } else {
                GameData.activeGame.remainingMillis = 0
            }
            GameData.activeGame.currentPhase = GameData.PHASE_PRODUCTION
            startActivity(Intent(this, ProductionActivity::class.java))
        }
    }

    private fun showExecutionFor(nation: String) {
        val state = GameData.activeGame.getNation(nation)
        val nationEmoji = GameData.getNationEmoji(nation)
        val sb = StringBuilder()

        // Titel: Emoji + Name
        sb.append("<b>$nationEmoji $nation</b><br>")
        sb.append("🛢️ Bid: <b>${state.oilBid}</b><br><br>")
        sb.append("ORDERS:<br>")
        sb.append("----------------<br>")

        var hasOrders = false
        for ((index, move) in state.movements.withIndex()) {
            val cmd = move.first
            val tgt = move.second

            if (cmd.isNotEmpty() || tgt.isNotEmpty()) {
                val type = GameData.getCommandType(cmd)
                val owner = GameData.getTerritoryOwner(tgt)

                // Name des Landes (z.B. Germany) holen
                // Anzeige: 1. 55 (GROUND) -> G-5 (✙ Germany)
                val locationInfo = if(owner.isNotEmpty()) {
                    val flag = GameData.getNationEmoji(owner)
                    "($flag $owner)"
                } else {
                    ""
                }

                // Fettgedruckte Befehle und Ziele
                sb.append("${index + 1}. <b>$cmd</b> ($type) -> <b>$tgt</b> $locationInfo<br>")
                hasOrders = true
            }
        }

        if (!hasOrders) sb.append("No orders issued.<br>")

        // HTML rendern für fette Schrift
        tvDetails.text = Html.fromHtml(sb.toString(), Html.FROM_HTML_MODE_COMPACT)
    }
}