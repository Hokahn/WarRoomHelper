package com.hokahn.warroom

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<android.view.View>(android.R.id.content).setBackgroundResource(R.color.wr_parchment)

        val btnNewGame = findViewById<Button>(R.id.btnNewGame)
        btnNewGame.setOnClickListener {
            val options = arrayOf("Start New Game", "Open Production Calculator")

            AlertDialog.Builder(this)
                .setTitle("Select Mode")
                .setItems(options) { _, which ->
                    if (which == 0) {
                        val intent = Intent(this, SetupActivity::class.java)
                        startActivity(intent)
                    } else {
                        val intent = Intent(this, CalculatorActivity::class.java)
                        startActivity(intent)
                    }
                }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadGameList()
    }

    private fun loadGameList() {
        val gameListContainer = findViewById<LinearLayout>(R.id.gameListContainer)
        gameListContainer.removeAllViews()

        val savedGames = GameData.getSavedGames(this)

        if (savedGames.isEmpty()) {
            val tv = TextView(this)
            tv.text = "No Games Found."
            tv.textSize = 18f
            tv.gravity = Gravity.CENTER
            tv.setTextColor(getColor(R.color.wr_text))
            tv.setPadding(30, 30, 30, 30)
            gameListContainer.addView(tv)
        } else {
            for (gameName in savedGames) {
                val row = LinearLayout(this)
                row.orientation = LinearLayout.HORIZONTAL
                row.setPadding(10, 10, 10, 20)

                val btnLoad = Button(this)
                btnLoad.text = "LOAD: $gameName"
                btnLoad.setBackgroundColor(getColor(R.color.wr_gold))
                btnLoad.setTextColor(getColor(R.color.black))
                val paramsLoad = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                paramsLoad.marginEnd = 10
                btnLoad.layoutParams = paramsLoad

                val btnDelete = Button(this)
                btnDelete.text = "🗑"
                btnDelete.setBackgroundColor(getColor(R.color.wr_red))
                btnDelete.setTextColor(getColor(R.color.white))
                val paramsDel = LinearLayout.LayoutParams(150, LinearLayout.LayoutParams.WRAP_CONTENT)
                btnDelete.layoutParams = paramsDel

                btnLoad.setOnClickListener {
                    GameData.loadGame(this, gameName)

                    val targetActivity = when (GameData.activeGame.currentPhase) {
                        GameData.PHASE_ROUND_START -> RoundStartActivity::class.java
                        GameData.PHASE_PLANNING -> PlanningActivity::class.java
                        GameData.PHASE_EXECUTION -> ExecutionActivity::class.java
                        GameData.PHASE_PRODUCTION -> ProductionActivity::class.java
                        GameData.PHASE_PROD_SUMMARY -> ProductionSummaryActivity::class.java
                        else -> RoundStartActivity::class.java
                    }
                    startActivity(Intent(this, targetActivity))
                }

                btnDelete.setOnClickListener {
                    AlertDialog.Builder(this)
                        .setTitle("Delete Game?")
                        .setMessage("Do you really want to delete '$gameName'?")
                        .setPositiveButton("Yes") { _, _ ->
                            GameData.deleteGame(this, gameName)
                            loadGameList()
                        }
                        .setNegativeButton("No", null)
                        .show()
                }

                row.addView(btnLoad)
                row.addView(btnDelete)
                gameListContainer.addView(row)
            }
        }
    }
}