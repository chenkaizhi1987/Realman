package com.example.snakeandroid

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var snakeGameView: SnakeGameView
    private lateinit var scoreView: TextView
    private lateinit var statusView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        snakeGameView = findViewById(R.id.snakeGameView)
        scoreView = findViewById(R.id.tvScore)
        statusView = findViewById(R.id.tvStatus)

        findViewById<Button>(R.id.btnUp).setOnClickListener {
            snakeGameView.setDirection(SnakeGameView.Direction.UP)
        }
        findViewById<Button>(R.id.btnDown).setOnClickListener {
            snakeGameView.setDirection(SnakeGameView.Direction.DOWN)
        }
        findViewById<Button>(R.id.btnLeft).setOnClickListener {
            snakeGameView.setDirection(SnakeGameView.Direction.LEFT)
        }
        findViewById<Button>(R.id.btnRight).setOnClickListener {
            snakeGameView.setDirection(SnakeGameView.Direction.RIGHT)
        }

        findViewById<Button>(R.id.btnRestart).setOnClickListener {
            snakeGameView.restartGame()
            statusView.text = getString(R.string.status_ready)
        }

        snakeGameView.setOnScoreChanged { score ->
            scoreView.text = getString(R.string.score_format, score)
        }

        snakeGameView.setOnGameStarted {
            statusView.text = getString(R.string.status_running)
        }

        snakeGameView.setOnGameOver { score ->
            statusView.text = getString(R.string.status_game_over)
            Toast.makeText(this, getString(R.string.toast_game_over, score), Toast.LENGTH_SHORT).show()
        }

        scoreView.text = getString(R.string.score_format, 0)
        statusView.text = getString(R.string.status_ready)
    }

    override fun onPause() {
        super.onPause()
        snakeGameView.pauseGame()
    }

    override fun onResume() {
        super.onResume()
        snakeGameView.resumeGame()
    }
}
