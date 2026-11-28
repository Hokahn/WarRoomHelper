package com.hokahn.warroom

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class RoundStartActivity : AppCompatActivity() {

    private lateinit var llContainer: LinearLayout
    // Wir speichern Referenzen zu den Checkboxen, um sie später auszulesen
    private val nationCheckBoxes = mutableMapOf<String, CheckBox>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_round_start)

        GameData.activeGame.currentPhase = GameData.PHASE_ROUND_START
        GameData.saveGame(this)

        val tvTitle = findViewById<TextView>(R.id.tvRoundTitle)
        val tvInfo = findViewById<TextView>(R.id.tvGameInfo)
        llContainer = findViewById(R.id.llNationsContainer)

        tvTitle.text = "ROUND ${GameData.activeGame.round}"

        val timerText = if(GameData.activeGame.timerDuration > 0) "${GameData.activeGame.timerDuration} min" else "No Timer"
        tvInfo.text = "${GameData.activeGame.gameName}\n\nScenario: ${GameData.activeGame.scenario}\nTimer: $timerText"

        // Dynamisch Checkboxen für jede Nation erstellen
        populateNationList()

        findViewById<Button>(R.id.btnStartRound).setOnClickListener {
            // Speichern der Disrupted States
            GameData.activeGame.disruptedNations.clear()

            for ((nation, checkBox) in nationCheckBoxes) {
                if (checkBox.isChecked) {
                    GameData.activeGame.disruptedNations.add(nation)
                }
            }

            val minutes = GameData.activeGame.timerDuration
            if (minutes > 0) {
                GameData.activeGame.remainingMillis = minutes * 60 * 1000L
            } else {
                GameData.activeGame.remainingMillis = 0
            }

            GameData.activeGame.currentPhase = GameData.PHASE_PLANNING
            GameData.saveGame(this)

            startActivity(Intent(this, PlanningActivity::class.java))
            finish()
        }

        findViewById<Button>(R.id.btnExit).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }

    private fun populateNationList() {
        llContainer.removeAllViews()
        nationCheckBoxes.clear()

        for (nation in GameData.activeGame.nations) {
            val cb = CheckBox(this)
            val emoji = GameData.getNationEmoji(nation)

            cb.text = "$emoji $nation"
            cb.textSize = 18f
            cb.setTextColor(Color.BLACK)

            // Status laden (falls bereits gespeichert)
            if (GameData.activeGame.disruptedNations.contains(nation)) {
                cb.isChecked = true
            }

            // Wenn angehakt, färben wir den Text rot (als Warnung)
            cb.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    cb.setTextColor(Color.RED)
                    cb.text = "$emoji $nation (Disrupted)"
                } else {
                    cb.setTextColor(Color.BLACK)
                    cb.text = "$emoji $nation"
                }
            }

            // Initiale Farbe setzen
            if (cb.isChecked) {
                cb.setTextColor(Color.RED)
                cb.text = "$emoji $nation (Disrupted)"
            }

            llContainer.addView(cb)
            nationCheckBoxes[nation] = cb
        }
    }

    override fun onPause() {
        super.onPause()
        // Status speichern beim Verlassen (Auto-Save)
        GameData.activeGame.disruptedNations.clear()
        for ((nation, checkBox) in nationCheckBoxes) {
            if (checkBox.isChecked) {
                GameData.activeGame.disruptedNations.add(nation)
            }
        }
        GameData.saveGame(this)
    }

    override fun onBackPressed() {
        startActivity(Intent(this, MainActivity::class.java))
    }
}