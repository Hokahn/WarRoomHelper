package com.hokahn.warroom

import android.os.Bundle
import android.text.Html
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val tvDetails = findViewById<TextView>(R.id.tvHistoryDetails)
        val btnBack = findViewById<Button>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        val sb = StringBuilder()
        val history = GameData.activeGame.pastRounds

        if (history.isEmpty()) {
            sb.append("No past rounds.")
        } else {
            for (pastState in history.reversed()) {
                sb.append("▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬<br>")
                sb.append("<b>ROUND ${pastState.round}</b><br>")
                sb.append("▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬<br>")

                for (nation in pastState.nations) {
                    val nationState = pastState.nationData[nation] ?: continue
                    val flag = GameData.getNationEmoji(nation)

                    sb.append("<br><b>$flag $nation</b><br>")
                    if(nationState.oilBid > 0) sb.append("  Bid: <b>${nationState.oilBid}</b> 🛢️<br>")

                    var hasMoves = false
                    for (move in nationState.movements) {
                        if (move.first.isNotEmpty() || move.second.isNotEmpty()) {
                            if(!hasMoves) { sb.append("  Orders:<br>"); hasMoves = true }

                            val type = GameData.getCommandType(move.first)
                            val owner = GameData.getTerritoryOwner(move.second)
                            val locationInfo = if(owner.isNotEmpty()) {
                                val f = GameData.getNationEmoji(owner)
                                "($f $owner)"
                            } else ""

                            // Fettgedruckte Befehle
                            sb.append("   - <b>${move.first}</b> ($type) -> <b>${move.second}</b> $locationInfo<br>")
                        }
                    }

                    if (nationState.purchases.any { it.value > 0 }) {
                        sb.append("  Buys:<br>")
                        for ((unit, count) in nationState.purchases) {
                            if (count > 0) {
                                val name = GameData.unitNames[unit] ?: unit
                                val unitEmoji = if (unit == "CG") "" else GameData.getUnitCategoryEmoji(unit)
                                sb.append("   - $count x $unitEmoji $name<br>")
                            }
                        }
                    }
                }
                sb.append("<br><br>")
            }
        }

        // HTML rendern
        tvDetails.text = Html.fromHtml(sb.toString(), Html.FROM_HTML_MODE_COMPACT)
    }
}