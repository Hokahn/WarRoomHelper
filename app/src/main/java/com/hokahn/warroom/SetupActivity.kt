package com.hokahn.warroom

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SetupActivity : AppCompatActivity() {

    private val selectedNations = mutableListOf<String>()
    private lateinit var spinnerNation: Spinner
    private lateinit var spinnerVersion: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setup)

        val etGameName = findViewById<EditText>(R.id.etGameName)
        spinnerVersion = findViewById(R.id.spinnerVersion)
        spinnerNation = findViewById(R.id.spinnerNation)
        val spinnerTimer = findViewById<Spinner>(R.id.spinnerTimer)
        val btnAdd = findViewById<Button>(R.id.btnAddNation)
        val tvList = findViewById<TextView>(R.id.tvNationList)
        val btnStart = findViewById<Button>(R.id.btnStartPlanning)

        // 1. Szenarien laden
        val versions = GameData.scenarioNations.keys.toList()
        spinnerVersion.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, versions)

        // 2. Timer Liste generieren (No Timer, 1 min ... 60 min)
        val timerOptions = mutableListOf("No Timer")
        for (i in 1..60) {
            timerOptions.add("$i min")
        }
        spinnerTimer.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, timerOptions)
        spinnerTimer.setSelection(0) // Das erste Element ist immer"No Timer"

        // 3. Listener für Szenario-Wechsel (Filtert Nationen)
        spinnerVersion.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateNationSpinner()
                // Reset Selection wenn Szenario wechselt
                selectedNations.clear()
                tvList.text = ""
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Initiale Nationen laden
        updateNationSpinner()

        btnAdd.setOnClickListener {
            val nation = spinnerNation.selectedItem?.toString() ?: return@setOnClickListener
            if (!selectedNations.contains(nation)) {
                selectedNations.add(nation)
                tvList.text = selectedNations.joinToString("\n")
            }
        }

        btnStart.setOnClickListener {
            if (selectedNations.isEmpty()) {
                Toast.makeText(this, "Select at least one nation", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            GameData.activeGame = GameState()
            GameData.activeGame.gameName = etGameName.text.toString().ifEmpty { "Unnamed Game" }
            GameData.activeGame.scenario = spinnerVersion.selectedItem.toString()
            GameData.activeGame.nations.addAll(selectedNations)

            // Timer Logik auslesen
            val timerSelection = spinnerTimer.selectedItemPosition // Index 0 = No Timer, Index 1 = 1 min
            GameData.activeGame.timerDuration = timerSelection // Index entspricht genau den Minuten (0 = aus)

            GameData.activeGame.currentPhase = GameData.PHASE_ROUND_START
            val intent = Intent(this, RoundStartActivity::class.java)
            startActivity(intent)
        }
    }

    private fun updateNationSpinner() {
        val scenario = spinnerVersion.selectedItem.toString()
        val availableNations = GameData.scenarioNations[scenario] ?: emptyList()

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, availableNations)
        spinnerNation.adapter = adapter
    }
}