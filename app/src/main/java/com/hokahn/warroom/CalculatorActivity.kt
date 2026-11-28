package com.hokahn.warroom

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class CalculatorActivity : AppCompatActivity() {

    val purchaseCounts = mutableMapOf<String, Int>()

    lateinit var etOil: EditText
    lateinit var etIron: EditText
    lateinit var etOsr: EditText
    lateinit var tvSubtotal: TextView
    lateinit var tvRemaining: TextView
    lateinit var spinnerTrade: Spinner

    lateinit var etCgOil: EditText
    lateinit var etCgIron: EditText
    lateinit var etCgOsr: EditText
    lateinit var tvCgError: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculator)

        etOil = findViewById(R.id.etOil)
        etIron = findViewById(R.id.etIron)
        etOsr = findViewById(R.id.etOsr)
        tvSubtotal = findViewById(R.id.tvSubtotal)
        tvRemaining = findViewById(R.id.tvRemaining)
        spinnerTrade = findViewById(R.id.spinnerTrade)

        etOil.hint = "🛢️ Oil"
        etIron.hint = "🔩 Iron"
        etOsr.hint = "🌾 OSR"

        val purchaseContainer = findViewById<LinearLayout>(R.id.purchaseList)
        setupUnitList(purchaseContainer)
        setupCgSection(purchaseContainer)
        setupTradeSpinner()

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { calculateTotals() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        etOil.addTextChangedListener(watcher); etIron.addTextChangedListener(watcher); etOsr.addTextChangedListener(watcher)
        etCgOil.addTextChangedListener(watcher); etCgIron.addTextChangedListener(watcher); etCgOsr.addTextChangedListener(watcher)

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
        if (remOil < 0 || remIron < 0 || remOsr < 0) tvRemaining.setTextColor(Color.RED) else tvRemaining.setTextColor(Color.BLACK)
    }
}