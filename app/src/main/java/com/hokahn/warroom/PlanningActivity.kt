package com.hokahn.warroom

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

@SuppressLint("SetTextI18n", "HardcodedText")
class PlanningActivity : AppCompatActivity() {

    private var countDownTimer: CountDownTimer? = null
    private var currentNationIndex = 0
    private val slotIds = listOf(
        R.id.slot1, R.id.slot2, R.id.slot3,
        R.id.slot4, R.id.slot5, R.id.slot6,
        R.id.slot7, R.id.slot8, R.id.slot9
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_planning)

        GameData.activeGame.currentPhase = GameData.PHASE_PLANNING

        val spinnerNation = findViewById<Spinner>(R.id.spinnerCurrentNation)
        val tvRound = findViewById<TextView>(R.id.tvRound)

        tvRound.text = "Round ${GameData.activeGame.round}"

        tvRound.setOnClickListener {
            if (GameData.activeGame.pastRounds.isNotEmpty()) {
                startActivity(Intent(this, HistoryActivity::class.java))
            } else {
                Toast.makeText(this, "No history available (Round 1)", Toast.LENGTH_SHORT).show()
            }
        }

        val nationList = GameData.activeGame.nations
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, nationList)
        spinnerNation.adapter = adapter

        loadNationData(nationList[0])

        spinnerNation.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                saveNationData(nationList[currentNationIndex])
                currentNationIndex = position
                loadNationData(nationList[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        findViewById<Button>(R.id.btnExit).setOnClickListener {
            saveStateAndExit()
        }

        findViewById<Button>(R.id.btnFinishPlanning).setOnClickListener {
            finishPlanning()
        }
    }

    override fun onResume() {
        super.onResume()
        val tvTimer = findViewById<TextView>(R.id.tvTimer)
        if (GameData.activeGame.timerDuration > 0) {
            val millis = if(GameData.activeGame.remainingMillis > 0) GameData.activeGame.remainingMillis else GameData.activeGame.timerDuration * 60 * 1000L
            startTimer(millis, tvTimer)
        } else {
            tvTimer.text = "--"
        }
    }

    private fun saveStateAndExit() {
        countDownTimer?.cancel()
        saveNationData(GameData.activeGame.nations[currentNationIndex])
        GameData.saveGame(this)
        startActivity(Intent(this, MainActivity::class.java))
    }

    override fun onPause() {
        super.onPause()
        countDownTimer?.cancel()
        if (GameData.activeGame.nations.isNotEmpty()) {
            saveNationData(GameData.activeGame.nations[currentNationIndex])
        }
        GameData.saveGame(this)
    }

    private fun loadNationData(nation: String) {
        val state = GameData.activeGame.getNation(nation)
        val scenario = GameData.activeGame.scenario
        val disruptedList = GameData.activeGame.disruptedNations

        val etOilBid = findViewById<EditText>(R.id.etOilBid)

        // REGEL: China hat kein Öl
        if (nation == "China") {
            state.oilBid = 0 // Sicherstellen, dass es 0 ist
            etOilBid.setText("0")
            etOilBid.isEnabled = false // Eingabe sperren
            etOilBid.hint = "N/A"
        } else {
            etOilBid.isEnabled = true
            etOilBid.hint = "🛢️ Bid"
            // REGEL: Zeige immer 0 an, wenn 0 (statt leer)
            etOilBid.setText(state.oilBid.toString())
        }

        val maxOrders = GameData.getMaxOrders(nation, scenario, disruptedList)

        for (i in slotIds.indices) {
            val slotView = findViewById<View>(slotIds[i])
            val etCommand = slotView.findViewById<EditText>(R.id.etCommand)
            val etTarget = slotView.findViewById<EditText>(R.id.etTarget)
            val tvCmdRes = slotView.findViewById<TextView>(R.id.tvCommandResult)
            val tvTgtRes = slotView.findViewById<TextView>(R.id.tvTargetResult)

            val tvSlotTitle = slotView.findViewById<TextView>(R.id.tvSlotNumber)
            tvSlotTitle.text = "ACTION ${i + 1}"

            if (i >= maxOrders) {
                slotView.visibility = View.INVISIBLE
            } else {
                slotView.visibility = View.VISIBLE
                val move = state.movements[i]
                etCommand.setText(move.first)
                etTarget.setText(move.second)

                etCommand.typeface = Typeface.DEFAULT_BOLD
                etTarget.typeface = Typeface.DEFAULT_BOLD

                tvCmdRes.text = GameData.getCommandType(move.first)
                validateAndSetTargetText(move.second, tvTgtRes)
            }
        }
        setupListeners()
    }

    private fun validateAndSetTargetText(input: String, textView: TextView) {
        val parts = input.split("-")
        val prefix = if (parts.isNotEmpty()) parts[0] else ""

        if (prefix.length > 1) {
            textView.text = "⚠️ ERROR"
            textView.setTextColor(Color.RED)
            return
        }

        val owner = GameData.getTerritoryOwner(input)

        if (owner.isNotEmpty()) {
            val emoji = GameData.getNationEmoji(owner)
            textView.text = "$emoji $owner"
            textView.setTextColor(Color.parseColor("#009688"))
        } else if (input.isNotEmpty()) {
            textView.text = "⚠️ ERROR"
            textView.setTextColor(Color.RED)
        } else {
            textView.text = ""
        }
    }

    private fun saveNationData(nation: String) {
        val state = GameData.activeGame.getNation(nation)
        val etOil = findViewById<EditText>(R.id.etOilBid)

        // China kann kein Bid speichern (bleibt 0)
        if (nation != "China") {
            state.oilBid = etOil.text.toString().toIntOrNull() ?: 0
        } else {
            state.oilBid = 0
        }

        for (i in slotIds.indices) {
            val slotView = findViewById<View>(slotIds[i])
            val etCommand = slotView.findViewById<EditText>(R.id.etCommand)
            val etTarget = slotView.findViewById<EditText>(R.id.etTarget)
            state.movements[i] = Pair(etCommand.text.toString(), etTarget.text.toString())
        }
    }

    private fun setupListeners() {
        for (id in slotIds) {
            val view = findViewById<View>(id)
            val etCmd = view.findViewById<EditText>(R.id.etCommand)
            val tvCmd = view.findViewById<TextView>(R.id.tvCommandResult)
            val etTgt = view.findViewById<EditText>(R.id.etTarget)
            val tvTgt = view.findViewById<TextView>(R.id.tvTargetResult)

            etCmd.addTextChangedListener(object: TextWatcher {
                override fun afterTextChanged(s: Editable?) { tvCmd.text = GameData.getCommandType(s.toString()) }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })

            etTgt.addTextChangedListener(object: TextWatcher {
                var isFormatting = false

                override fun afterTextChanged(s: Editable?) {
                    if (isFormatting || s == null) return
                    isFormatting = true

                    val input = s.toString()
                    var formatted = input.uppercase(Locale.ROOT)

                    val regex = Regex("^([A-Z]+)([0-9]+)$")
                    if (regex.matches(formatted)) {
                        formatted = formatted.replace(regex, "$1-$2")
                    }

                    if (formatted != input) {
                        etTgt.setText(formatted)
                        etTgt.setSelection(formatted.length)
                    }

                    validateAndSetTargetText(formatted, tvTgt)

                    isFormatting = false
                }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
        }
    }

    private fun finishPlanning() {
        countDownTimer?.cancel()
        saveNationData(GameData.activeGame.nations[currentNationIndex])
        GameData.activeGame.currentPhase = GameData.PHASE_EXECUTION
        GameData.saveGame(this)
        startActivity(Intent(this, ExecutionActivity::class.java))
        finish()
    }

    private fun startTimer(startTime: Long, tv: TextView) {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(startTime, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                GameData.activeGame.remainingMillis = millisUntilFinished
                val min = millisUntilFinished / 1000 / 60
                val sec = millisUntilFinished / 1000 % 60
                tv.text = String.format(Locale.US, "%02d:%02d", min, sec)
            }
            override fun onFinish() {
                tv.text = "00:00"
                finishPlanning()
            }
        }.start()
    }
}