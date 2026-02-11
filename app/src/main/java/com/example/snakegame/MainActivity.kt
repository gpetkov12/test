package com.example.snakegame

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var gameView: SnakeGameView
    private lateinit var scoreText: TextView
    private lateinit var startButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameView = findViewById(R.id.gameView)
        scoreText = findViewById(R.id.scoreText)
        startButton = findViewById(R.id.startButton)

        gameView.onScoreChanged = { score ->
            scoreText.text = "Score: $score"
        }

        gameView.onGameOver = { score ->
            startButton.text = "Play Again"
            startButton.visibility = android.view.View.VISIBLE
        }

        startButton.setOnClickListener {
            startButton.visibility = android.view.View.GONE
            gameView.startGame()
        }
    }
}
