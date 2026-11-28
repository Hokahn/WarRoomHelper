package com.hokahn.warroom

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class ProductionActivity : AppCompatActivity() {

    val purchaseCounts = mutableMapOf<String, Int>()

    // UI Elements
    lateinit var etOil: EditText
    lateinit var etIron: EditText
    lateinit var etOsr: EditText
    lateinit var tvSubtotal: TextView
    lateinit var tvRemaining: TextView
    lateinit var spinnerTrade: Spinner
    lateinit var spinnerNation: Spinner

    lateinit var etCgOil: EditText
    lateinit var etCgIron: EditText
    lateinit var etCgOsr: EditText
    lateinit var tvCgError: TextView
    lateinit var tvTimer: TextView

    var currentNationName: String = ""
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_production)

        GameData.activeGame.currentPhase = GameData.PHASE_PRODUCTION

        etOil = findViewById(R.id.etOil)
        etIron = findViewById(R.id.etIron)
        etOsr = findViewById(R.id.etOsr)
        tvSubtotal = findViewById(R.id.tvSubtotal)
        tvRemaining = findViewById(R.id.tvRemaining)
        spinnerTrade = findViewById(R.id.spinnerTrade)
        spinnerNation = findViewById(R.id.spinnerProdNation)
        tvTimer = findViewById(R.id.tvProdTimer)

        etOil.hint = "🛢️ Oil"
        etIron.hint = "🔩 Iron"
        etOsr.hint = "🌾 OSR"

        if (GameData.activeGame.timerDuration > 0) {
            val millis = if(GameData.activeGame.remainingMillis > 0) GameData.activeGame.remainingMillis else GameData.activeGame.timerDuration * 60 * 1000L
            startTimer(millis)
        } else {
            tvTimer.text = "--"
        }

        val purchaseContainer = findViewById<LinearLayout>(R.id.purchaseList)
        setupUnitList(purchaseContainer)
        setupCgSection(purchaseContainer)

        val nationList = GameData.activeGame.nations
        val nationAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, nationList)
        spinnerNation.adapter = nationAdapter

        spinnerNation.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (currentNationName.isNotEmpty()) saveCurrentNationState()
                currentNationName = nationList[position]
                loadNationData(currentNationName)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        setupTradeSpinner()
        setupButtons()

        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { if(currentNationName.isNotEmpty()) calculateTotals() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        etOil.addTextChangedListener(watcher); etIron.addTextChangedListener(watcher); etOsr.addTextChangedListener(watcher)
        etCgOil.addTextChangedListener(watcher); etCgIron.addTextChangedListener(watcher); etCgOsr.addTextChangedListener(watcher)
    }

    private fun startTimer(startTime: Long) {
        countDownTimer = object : CountDownTimer(startTime, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                GameData.activeGame.remainingMillis = millisUntilFinished
                val min = millisUntilFinished / 1000 / 60
                val sec = millisUntilFinished / 1000 % 60
                tvTimer.text = String.format(Locale.US, "%02d:%02d", min, sec)
            }
            override fun onFinish() {
                tvTimer.text = "00:00"
                finishProduction()
            }
        }.start()
    }

    override fun onPause() {
        super.onPause()
        countDownTimer?.cancel()
        saveCurrentNationState()
        GameData.saveGame(this)
    }

    private fun saveCurrentNationState() {
        val state = GameData.activeGame.getNation(currentNationName)

        // Wenn China, Öl nicht speichern (immer 0)
        if (currentNationName == "China") {
            state.oil = 0
        } else {
            state.oil = etOil.text.toString().toIntOrNull() ?: 0
        }

        state.iron = etIron.text.toString().toIntOrNull() ?: 0
        state.osr = etOsr.text.toString().toIntOrNull() ?: 0
        state.cgOil = etCgOil.text.toString().toIntOrNull() ?: 0
        state.cgIron = etCgIron.text.toString().toIntOrNull() ?: 0
        state.cgOsr = etCgOsr.text.toString().toIntOrNull() ?: 0
        state.purchases.clear()
        state.purchases.putAll(purchaseCounts)
        state.tradeAction = spinnerTrade.selectedItem.toString()
    }

    private fun loadNationData(nation: String) {
        val state = GameData.activeGame.getNation(nation)

        // 1. Öl-Eingabe sperren für China
        if (nation == "China") {
            etOil.setText("0")
            etOil.isEnabled = false
        } else {
            etOil.isEnabled = true
            etOil.setText(if (state.oil > 0) state.oil.toString() else "")
        }

        etIron.setText(if (state.iron > 0) state.iron.toString() else "")
        etOsr.setText(if (state.osr > 0) state.osr.toString() else "")
        etCgOil.setText(if (state.cgOil > 0) state.cgOil.toString() else "")
        etCgIron.setText(if (state.cgIron > 0) state.cgIron.toString() else "")
        etCgOsr.setText(if (state.cgOsr > 0) state.cgOsr.toString() else "")

        val tradeIdx = (spinnerTrade.adapter as ArrayAdapter<String>).getPosition(state.tradeAction)
        spinnerTrade.setSelection(if (tradeIdx >= 0) tradeIdx else 0)

        for (key in GameData.unitCosts.keys.plus("CG")) { purchaseCounts[key] = state.purchases[key] ?: 0 }

        // 2. Einheiten filtern (China darf keine Öl-Einheiten bauen)
        val purchaseContainer = findViewById<LinearLayout>(R.id.purchaseList)
        for (i in 0 until purchaseContainer.childCount) {
            val view = purchaseContainer.getChildAt(i)
            if (view is LinearLayout && view.tag != null) {
                val unit = view.tag as String

                // CG immer anzeigen
                if (unit == "CG") {
                    view.visibility = View.VISIBLE
                    continue
                }

                val costs = GameData.unitCosts[unit]
                if (costs != null) {
                    val oilCost = costs.first

                    // Wenn China UND Einheit kostet Öl -> Verstecken
                    if (nation == "China" && oilCost > 0) {
                        view.visibility = View.GONE
                        // Sicherstellen, dass Count 0 ist, damit keine versteckten Kosten entstehen
                        purchaseCounts[unit] = 0
                        val tvCount = view.getChildAt(2) as TextView
                        tvCount.text = "0"
                    } else {
                        view.visibility = View.VISIBLE
                    }
                }
            }
        }

        updateUnitListUI()
        calculateTotals()
    }

    private fun setupUnitList(container: LinearLayout) {
        val units = listOf("INF", "ART", "ARM", "FTR", "BMR", "SS", "CR", "CV", "BB")

        for (unit in units) {
            val row = LinearLayout(this); row.orientation = LinearLayout.HORIZONTAL; row.gravity = Gravity.CENTER_VERTICAL; row.setPadding(0, 10, 0, 10); row.tag = unit

            val fullName = GameData.unitNames[unit] ?: unit
            val emoji = GameData.getUnitCategoryEmoji(unit)
            val costs = GameData.unitCosts[unit]
            val costString = GameData.getCostString(costs!!.first, costs.second, costs.third)

            val tvName = TextView(this)
            tvName.text = "$emoji $fullName\n$costString"
            tvName.textSize = 14f
            tvName.setTextColor(Color.BLACK)
            tvName.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            row.addView(tvName)

            val btnMinus = Button(this); btnMinus.text = "-"; btnMinus.layoutParams = LinearLayout.LayoutParams(100, LinearLayout.LayoutParams.WRAP_CONTENT); row.addView(btnMinus)
            val tvCount = TextView(this); tvCount.text = "0"; tvCount.gravity = Gravity.CENTER; tvCount.textSize = 18f; tvCount.setTextColor(Color.BLACK); tvCount.layoutParams = LinearLayout.LayoutParams(80, LinearLayout.LayoutParams.WRAP_CONTENT); row.addView(tvCount)
            val btnPlus = Button(this); btnPlus.text = "+"; btnPlus.layoutParams = LinearLayout.LayoutParams(100, LinearLayout.LayoutParams.WRAP_CONTENT); row.addView(btnPlus)

            container.addView(row)

            btnPlus.setOnClickListener { purchaseCounts[unit] = (purchaseCounts[unit] ?: 0) + 1; tvCount.text = purchaseCounts[unit].toString(); calculateTotals() }
            btnMinus.setOnClickListener { if ((purchaseCounts[unit] ?: 0) > 0) { purchaseCounts[unit] = purchaseCounts[unit]!! - 1; tvCount.text = purchaseCounts[unit].toString(); calculateTotals() } }
        }
    }

    private fun setupCgSection(container: LinearLayout) {
        val row = LinearLayout(this); row.orientation = LinearLayout.HORIZONTAL; row.gravity = Gravity.CENTER_VERTICAL; row.setPadding(0, 20, 0, 10); row.tag = "CG"

        val tvName = TextView(this)
        tvName.text = "Civil Goods (CG)\n(Mix 5 Any)"
        tvName.textSize = 14f
        tvName.setTextColor(Color.BLACK)
        tvName.setTypeface(null, android.graphics.Typeface.BOLD)
        tvName.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        row.addView(tvName)

        val btnMinus = Button(this); btnMinus.text = "-"; btnMinus.layoutParams = LinearLayout.LayoutParams(100, LinearLayout.LayoutParams.WRAP_CONTENT); row.addView(btnMinus)
        val tvCount = TextView(this); tvCount.text = "0"; tvCount.gravity = Gravity.CENTER; tvCount.textSize = 18f; tvCount.setTextColor(Color.BLACK); tvCount.layoutParams = LinearLayout.LayoutParams(80, LinearLayout.LayoutParams.WRAP_CONTENT); row.addView(tvCount)
        val btnPlus = Button(this); btnPlus.text = "+"; btnPlus.layoutParams = LinearLayout.LayoutParams(100, LinearLayout.LayoutParams.WRAP_CONTENT); row.addView(btnPlus)

        btnPlus.setOnClickListener { purchaseCounts["CG"] = (purchaseCounts["CG"] ?: 0) + 1; tvCount.text = purchaseCounts["CG"].toString(); calculateTotals() }
        btnMinus.setOnClickListener { if ((purchaseCounts["CG"] ?: 0) > 0) { purchaseCounts["CG"] = purchaseCounts["CG"]!! - 1; tvCount.text = purchaseCounts["CG"].toString(); calculateTotals() } }
        container.addView(row)

        val cgTitle = TextView(this); cgTitle.text = "Payment for CG:"; cgTitle.textSize = 12f; container.addView(cgTitle)
        val cgRow = LinearLayout(this); cgRow.orientation = LinearLayout.HORIZONTAL; cgRow.weightSum = 3f
        etCgOil = EditText(this); etCgOil.hint = "🛢️"; etCgOil.inputType = android.text.InputType.TYPE_CLASS_NUMBER; etCgOil.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        etCgIron = EditText(this); etCgIron.hint = "🔩"; etCgIron.inputType = android.text.InputType.TYPE_CLASS_NUMBER; etCgIron.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        etCgOsr = EditText(this); etCgOsr.hint = "🌾"; etCgOsr.inputType = android.text.InputType.TYPE_CLASS_NUMBER; etCgOsr.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        cgRow.addView(etCgOil); cgRow.addView(etCgIron); cgRow.addView(etCgOsr); container.addView(cgRow)
        tvCgError = TextView(this); tvCgError.text = ""; tvCgError.setTextColor(Color.RED); container.addView(tvCgError)
    }

    private fun updateUnitListUI() {
        val mainContainer = findViewById<LinearLayout>(R.id.purchaseList)
        for (i in 0 until mainContainer.childCount) {
            val view = mainContainer.getChildAt(i)
            if (view is LinearLayout && view.tag != null) {
                val unit = view.tag as String
                val count = purchaseCounts[unit] ?: 0
                val tvCount = view.getChildAt(2) as TextView
                tvCount.text = count.toString()
            }
        }
    }

    private fun setupTradeSpinner() {
        val trades = listOf("No Trade", "2 🛢️ -> 3 🔩", "2 🛢️ -> 5 🌾", "3 🔩 -> 2 🛢️", "3 🔩 -> 5 🌾", "5 🌾 -> 2 🛢️", "5 🌾 -> 3 🔩")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, trades)
        spinnerTrade.adapter = adapter
        spinnerTrade.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: android.view.View?, p2: Int, p3: Long) { calculateTotals() }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }

    private fun calculateTotals() {
        var oil = etOil.text.toString().toIntOrNull() ?: 0; var iron = etIron.text.toString().toIntOrNull() ?: 0; var osr = etOsr.text.toString().toIntOrNull() ?: 0
        val trade = spinnerTrade.selectedItem?.toString() ?: "No Trade"
        if (trade.startsWith("2 🛢️")) { oil -= 2; if(trade.contains("3 🔩")) iron+=3 else osr+=5 } else if (trade.startsWith("3 🔩")) { iron -= 3; if(trade.contains("2 🛢️")) oil+=2 else osr+=5 } else if (trade.startsWith("5 🌾")) { osr -= 5; if(trade.contains("2 🛢️")) oil+=2 else iron+=3 }
        tvSubtotal.text = "Available: $oil 🛢️, $iron 🔩, $osr 🌾"
        var costOil = 0; var costIron = 0; var costOsr = 0
        val cgOilPay = etCgOil.text.toString().toIntOrNull() ?: 0; val cgIronPay = etCgIron.text.toString().toIntOrNull() ?: 0; val cgOsrPay = etCgOsr.text.toString().toIntOrNull() ?: 0
        costOil += cgOilPay; costIron += cgIronPay; costOsr += cgOsrPay
        val cgCount = purchaseCounts["CG"] ?: 0; val cgTotalPaid = cgOilPay + cgIronPay + cgOsrPay; val cgRequired = cgCount * 5
        if (cgCount > 0) { if (cgTotalPaid != cgRequired) { tvCgError.text = "Missing: $cgRequired (Is: $cgTotalPaid)"; tvCgError.setTextColor(Color.RED) } else { tvCgError.text = "OK"; tvCgError.setTextColor(Color.parseColor("#1B5E20")) } } else { tvCgError.text = "" }
        for ((unit, count) in purchaseCounts) { if (count > 0 && unit != "CG") { val costs = GameData.unitCosts[unit]; if (costs != null) { costOil += costs.first * count; costIron += costs.second * count; costOsr += costs.third * count } } }
        findViewById<TextView>(R.id.tvTotalCost).text = "Cost: $costOil 🛢️, $costIron 🔩, $costOsr 🌾"
        val remOil = oil - costOil; val remIron = iron - costIron; val remOsr = osr - costOsr
        tvRemaining.text = "Remaining: $remOil 🛢️, $remIron 🔩, $remOsr 🌾"
        val btnNext = findViewById<Button>(R.id.btnNextRound)
        val validResources = (remOil >= 0 && remIron >= 0 && remOsr >= 0); val validCG = (cgCount == 0 || cgTotalPaid == cgRequired)
        btnNext.isEnabled = (validResources && validCG); if (!validResources) tvRemaining.setTextColor(Color.RED) else tvRemaining.setTextColor(Color.BLACK)
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnExit).setOnClickListener {
            saveCurrentNationState()
            GameData.saveGame(this)
            startActivity(Intent(this, MainActivity::class.java))
        }

        val btnNext = findViewById<Button>(R.id.btnNextRound)
        btnNext.text = "Finish Production"

        btnNext.setOnClickListener {
            finishProduction()
        }
    }

    private fun finishProduction() {
        countDownTimer?.cancel()
        saveCurrentNationState()
        GameData.activeGame.currentPhase = GameData.PHASE_PROD_SUMMARY
        GameData.saveGame(this)
        startActivity(Intent(this, ProductionSummaryActivity::class.java))
    }
}