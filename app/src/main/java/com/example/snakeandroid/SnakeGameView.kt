package com.example.snakeandroid

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import java.util.ArrayDeque
import kotlin.math.min
import kotlin.random.Random

class SnakeGameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    enum class Direction { UP, DOWN, LEFT, RIGHT }

    private data class Cell(val x: Int, val y: Int)

    private val columns = 20
    private val rows = 30
    private val frameMillis = 170L

    private val random = Random(System.currentTimeMillis())
    private val snake = ArrayDeque<Cell>()

    private var direction = Direction.RIGHT
    private var pendingDirection = Direction.RIGHT
    private var food = Cell(0, 0)

    private var score = 0
    private var running = false
    private var gameOver = false
    private var resumeAfterPause = false

    private var cellSize = 0f
    private var boardOffsetX = 0f
    private var boardOffsetY = 0f

    private var scoreChangedListener: (Int) -> Unit = {}
    private var gameStartedListener: () -> Unit = {}
    private var gameOverListener: (Int) -> Unit = {}

    private val boardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.snake_bg)
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.snake_grid)
        strokeWidth = 1f
    }

    private val snakeHeadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.snake_head)
        style = Paint.Style.FILL
    }

    private val snakeBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.snake_body)
        style = Paint.Style.FILL
    }

    private val foodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.snake_food)
        style = Paint.Style.FILL
    }

    private val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = 42f
        textAlign = Paint.Align.CENTER
    }

    private val handler = Handler(Looper.getMainLooper())
    private val gameLoop = object : Runnable {
        override fun run() {
            if (!running) return
            step()
            invalidate()
            handler.postDelayed(this, frameMillis)
        }
    }

    init {
        resetGame(Direction.RIGHT)
    }

    fun setOnScoreChanged(listener: (Int) -> Unit) {
        scoreChangedListener = listener
    }

    fun setOnGameStarted(listener: () -> Unit) {
        gameStartedListener = listener
    }

    fun setOnGameOver(listener: (Int) -> Unit) {
        gameOverListener = listener
    }

    fun setDirection(newDirection: Direction) {
        if (snake.size > 1 && isOpposite(direction, newDirection)) {
            return
        }

        pendingDirection = newDirection

        if (!running) {
            if (gameOver) {
                resetGame(newDirection)
            }
            startLoop()
            gameStartedListener.invoke()
        }
    }

    fun restartGame() {
        stopLoop()
        resumeAfterPause = false
        resetGame(Direction.RIGHT)
        invalidate()
    }

    fun pauseGame() {
        resumeAfterPause = running
        stopLoop()
    }

    fun resumeGame() {
        if (resumeAfterPause && !gameOver) {
            startLoop()
            gameStartedListener.invoke()
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopLoop()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        if (w <= 0 || h <= 0) return

        cellSize = min(w / columns.toFloat(), h / rows.toFloat())
        val boardWidth = columns * cellSize
        val boardHeight = rows * cellSize

        boardOffsetX = (w - boardWidth) / 2f
        boardOffsetY = (h - boardHeight) / 2f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (cellSize <= 0f) return

        val boardRight = boardOffsetX + (columns * cellSize)
        val boardBottom = boardOffsetY + (rows * cellSize)

        canvas.drawRect(boardOffsetX, boardOffsetY, boardRight, boardBottom, boardPaint)

        for (x in 0..columns) {
            val drawX = boardOffsetX + (x * cellSize)
            canvas.drawLine(drawX, boardOffsetY, drawX, boardBottom, gridPaint)
        }

        for (y in 0..rows) {
            val drawY = boardOffsetY + (y * cellSize)
            canvas.drawLine(boardOffsetX, drawY, boardRight, drawY, gridPaint)
        }

        val foodCx = boardOffsetX + ((food.x + 0.5f) * cellSize)
        val foodCy = boardOffsetY + ((food.y + 0.5f) * cellSize)
        canvas.drawCircle(foodCx, foodCy, cellSize * 0.34f, foodPaint)

        snake.forEachIndexed { index, cell ->
            val left = boardOffsetX + (cell.x * cellSize) + 2f
            val top = boardOffsetY + (cell.y * cellSize) + 2f
            val right = left + cellSize - 4f
            val bottom = top + cellSize - 4f
            canvas.drawRect(left, top, right, bottom, if (index == 0) snakeHeadPaint else snakeBodyPaint)
        }

        if (!running) {
            val hint = if (gameOver) {
                context.getString(R.string.hint_game_over)
            } else {
                context.getString(R.string.hint_ready)
            }
            canvas.drawText(hint, width / 2f, height - 32f, hintPaint)
        }
    }

    private fun step() {
        if (snake.isEmpty()) return

        if (!isOpposite(direction, pendingDirection) || snake.size <= 1) {
            direction = pendingDirection
        }

        val head = snake.first()
        val nextHead = when (direction) {
            Direction.UP -> Cell(head.x, head.y - 1)
            Direction.DOWN -> Cell(head.x, head.y + 1)
            Direction.LEFT -> Cell(head.x - 1, head.y)
            Direction.RIGHT -> Cell(head.x + 1, head.y)
        }

        val hitsWall =
            nextHead.x < 0 || nextHead.x >= columns || nextHead.y < 0 || nextHead.y >= rows
        if (hitsWall) {
            handleGameOver()
            return
        }

        val grows = nextHead == food
        val tail = snake.last()
        val hitsBody = snake.contains(nextHead) && (grows || nextHead != tail)
        if (hitsBody) {
            handleGameOver()
            return
        }

        snake.addFirst(nextHead)

        if (grows) {
            score += 1
            scoreChangedListener.invoke(score)
            placeFood()
        } else {
            snake.removeLast()
        }
    }

    private fun handleGameOver() {
        stopLoop()
        gameOver = true
        resumeAfterPause = false
        gameOverListener.invoke(score)
    }

    private fun resetGame(startDirection: Direction) {
        snake.clear()
        val centerX = columns / 2
        val centerY = rows / 2
        snake.addLast(Cell(centerX, centerY))
        snake.addLast(Cell(centerX - 1, centerY))
        snake.addLast(Cell(centerX - 2, centerY))

        direction = startDirection
        pendingDirection = startDirection
        score = 0
        running = false
        gameOver = false

        placeFood()
        scoreChangedListener.invoke(score)
    }

    private fun placeFood() {
        if (snake.size >= columns * rows) {
            return
        }

        do {
            food = Cell(random.nextInt(columns), random.nextInt(rows))
        } while (snake.contains(food))
    }

    private fun startLoop() {
        if (running) return
        running = true
        handler.removeCallbacks(gameLoop)
        handler.postDelayed(gameLoop, frameMillis)
    }

    private fun stopLoop() {
        running = false
        handler.removeCallbacks(gameLoop)
    }

    private fun isOpposite(current: Direction, next: Direction): Boolean {
        return (current == Direction.UP && next == Direction.DOWN) ||
            (current == Direction.DOWN && next == Direction.UP) ||
            (current == Direction.LEFT && next == Direction.RIGHT) ||
            (current == Direction.RIGHT && next == Direction.LEFT)
    }
}
