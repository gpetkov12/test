package com.example.snakegame

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.min

class SnakeGameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    companion object {
        private const val GRID_SIZE = 20
        private const val TICK_MS = 150L
    }

    private val game = SnakeGame(GRID_SIZE, GRID_SIZE)
    private val handler = Handler(Looper.getMainLooper())

    private var cellSize = 0f
    private var offsetX = 0f
    private var offsetY = 0f

    private var touchStartX = 0f
    private var touchStartY = 0f

    var onScoreChanged: ((Int) -> Unit)? = null
    var onGameOver: ((Int) -> Unit)? = null

    private val bgPaint = Paint().apply { color = Color.parseColor("#1a1a2e") }
    private val gridPaint = Paint().apply {
        color = Color.parseColor("#16213e")
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }
    private val snakeHeadPaint = Paint().apply {
        color = Color.parseColor("#4ecca3")
        isAntiAlias = true
    }
    private val snakeBodyPaint = Paint().apply {
        color = Color.parseColor("#36b38a")
        isAntiAlias = true
    }
    private val foodPaint = Paint().apply {
        color = Color.parseColor("#e23e57")
        isAntiAlias = true
    }
    private val gameOverPaint = Paint().apply {
        color = Color.WHITE
        textSize = 64f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
        isFakeBoldText = true
    }
    private val subtextPaint = Paint().apply {
        color = Color.parseColor("#aaaaaa")
        textSize = 36f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    private val gameLoop = object : Runnable {
        override fun run() {
            if (!game.isGameOver) {
                game.update()
                onScoreChanged?.invoke(game.score)
                invalidate()
                if (game.isGameOver) {
                    onGameOver?.invoke(game.score)
                } else {
                    handler.postDelayed(this, TICK_MS)
                }
            }
        }
    }

    init {
        isFocusable = true
        isFocusableInTouchMode = true
    }

    fun startGame() {
        game.reset()
        onScoreChanged?.invoke(0)
        handler.removeCallbacks(gameLoop)
        handler.post(gameLoop)
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        cellSize = min(w.toFloat() / GRID_SIZE, h.toFloat() / GRID_SIZE)
        offsetX = (w - cellSize * GRID_SIZE) / 2f
        offsetY = (h - cellSize * GRID_SIZE) / 2f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Background
        canvas.drawColor(bgPaint.color)

        // Grid lines
        for (i in 0..GRID_SIZE) {
            val x = offsetX + i * cellSize
            val y = offsetY + i * cellSize
            canvas.drawLine(x, offsetY, x, offsetY + GRID_SIZE * cellSize, gridPaint)
            canvas.drawLine(offsetX, y, offsetX + GRID_SIZE * cellSize, y, gridPaint)
        }

        // Food
        val food = game.food
        val foodRect = cellRect(food.x, food.y, 0.8f)
        canvas.drawOval(foodRect, foodPaint)

        // Snake
        for ((i, segment) in game.snake.withIndex()) {
            val paint = if (i == 0) snakeHeadPaint else snakeBodyPaint
            val inset = if (i == 0) 0.05f else 0.1f
            val rect = cellRect(segment.x, segment.y, 1f - inset * 2)
            canvas.drawRoundRect(rect, cellSize * 0.25f, cellSize * 0.25f, paint)
        }

        // Game over overlay
        if (game.isGameOver) {
            val centerX = width / 2f
            val centerY = height / 2f
            canvas.drawText("GAME OVER", centerX, centerY - 20, gameOverPaint)
            canvas.drawText("Tap to restart", centerX, centerY + 40, subtextPaint)
        }
    }

    private fun cellRect(gridX: Int, gridY: Int, scale: Float): RectF {
        val margin = cellSize * (1f - scale) / 2f
        val left = offsetX + gridX * cellSize + margin
        val top = offsetY + gridY * cellSize + margin
        return RectF(left, top, left + cellSize * scale, top + cellSize * scale)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                touchStartX = event.x
                touchStartY = event.y
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (game.isGameOver) {
                    startGame()
                    return true
                }

                val dx = event.x - touchStartX
                val dy = event.y - touchStartY
                val minSwipe = cellSize * 2

                if (abs(dx) < minSwipe && abs(dy) < minSwipe) {
                    // Tap — use position relative to snake head to pick direction
                    val head = game.snake.first()
                    val headScreenX = offsetX + head.x * cellSize + cellSize / 2
                    val headScreenY = offsetY + head.y * cellSize + cellSize / 2
                    val tapDx = event.x - headScreenX
                    val tapDy = event.y - headScreenY
                    if (abs(tapDx) > abs(tapDy)) {
                        game.changeDirection(if (tapDx > 0) Direction.RIGHT else Direction.LEFT)
                    } else {
                        game.changeDirection(if (tapDy > 0) Direction.DOWN else Direction.UP)
                    }
                } else {
                    // Swipe
                    if (abs(dx) > abs(dy)) {
                        game.changeDirection(if (dx > 0) Direction.RIGHT else Direction.LEFT)
                    } else {
                        game.changeDirection(if (dy > 0) Direction.DOWN else Direction.UP)
                    }
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        handler.removeCallbacks(gameLoop)
    }
}
