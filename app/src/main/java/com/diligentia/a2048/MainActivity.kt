package com.diligentia.a2048

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var gameView: GameView
    private lateinit var scoreText: TextView
    private lateinit var bestText: TextView

    private var bestScore: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameView = findViewById(R.id.gameView)
        scoreText = findViewById(R.id.scoreValue)
        bestText = findViewById(R.id.bestValue)
        val newGameButton = findViewById<Button>(R.id.newGameButton)

        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        bestScore = prefs.getInt(KEY_BEST, 0)
        bestText.text = bestScore.toString()
        scoreText.text = gameView.score.toString()

        gameView.onScoreChanged = { score ->
            scoreText.text = score.toString()
            if (score > bestScore) {
                bestScore = score
                bestText.text = bestScore.toString()
                prefs.edit().putInt(KEY_BEST, bestScore).apply()
            }
        }

        gameView.onGameOver = { won ->
            val message = if (won) {
                getString(R.string.win_message)
            } else {
                getString(R.string.game_over_message)
            }
            AlertDialog.Builder(this)
                .setTitle(if (won) R.string.win_title else R.string.game_over_title)
                .setMessage(message)
                .setPositiveButton(R.string.new_game) { _, _ -> gameView.newGame() }
                .setCancelable(true)
                .show()
        }

        newGameButton.setOnClickListener { gameView.newGame() }
    }

    companion object {
        private const val PREFS = "a2048_prefs"
        private const val KEY_BEST = "best_score"
    }
}
