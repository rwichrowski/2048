package com.diligentia.a2048

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs

/**
 * Widok rysujący planszę 2048 na Canvas i zamieniający gesty przesunięcia na ruchy.
 */
class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val board = Board(4)

    /** Wywoływane po każdym ruchu zmieniającym wynik. */
    var onScoreChanged: ((Int) -> Unit)? = null

    /** Wywoływane gdy gra się kończy (przegrana lub osiągnięcie 2048). [won] = true jeśli 2048. */
    var onGameOver: ((won: Boolean) -> Unit)? = null

    private var gameOver = false
    private var won = false

    private val boardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFBBADA0.toInt() }
    private val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val boardRect = RectF()
    private var cellSize = 0f
    private val cellGap get() = cellSize * 0.12f
    private val cornerRadius get() = cellSize * 0.08f

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean = true

        override fun onFling(
            e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float
        ): Boolean {
            if (e1 == null) return false
            val dx = e2.x - e1.x
            val dy = e2.y - e1.y
            if (abs(dx) < SWIPE_THRESHOLD && abs(dy) < SWIPE_THRESHOLD) return false

            val direction = if (abs(dx) > abs(dy)) {
                if (dx > 0) Board.Direction.RIGHT else Board.Direction.LEFT
            } else {
                if (dy > 0) Board.Direction.DOWN else Board.Direction.UP
            }
            handleMove(direction)
            return true
        }
    })

    init {
        board.reset()
    }

    /** Rozpoczyna nową grę i odświeża widok. */
    fun newGame() {
        board.reset()
        gameOver = false
        won = false
        onScoreChanged?.invoke(board.score)
        invalidate()
    }

    val score: Int get() = board.score

    private fun handleMove(direction: Board.Direction) {
        if (gameOver) return
        val changed = board.move(direction)
        if (!changed) return

        onScoreChanged?.invoke(board.score)
        invalidate()

        if (!won && board.hasReached2048()) {
            won = true
            gameOver = true
            onGameOver?.invoke(true)
        } else if (!board.canMove()) {
            gameOver = true
            onGameOver?.invoke(false)
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // Widok kwadratowy: bok = mniejszy z dostępnych wymiarów.
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = MeasureSpec.getSize(heightMeasureSpec)
        val side = if (h == 0) w else minOf(w, h)
        setMeasuredDimension(side, side)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val side = minOf(w, h).toFloat()
        boardRect.set(0f, 0f, side, side)
        cellSize = side / board.size
        textPaint.textSize = cellSize * 0.4f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRoundRect(boardRect, cornerRadius, cornerRadius, boardPaint)

        for (r in 0 until board.size) {
            for (c in 0 until board.size) {
                val left = c * cellSize + cellGap
                val top = r * cellSize + cellGap
                val right = (c + 1) * cellSize - cellGap
                val bottom = (r + 1) * cellSize - cellGap
                val rect = RectF(left, top, right, bottom)

                val value = board.cells[r][c]
                cellPaint.color = colorForValue(value)
                canvas.drawRoundRect(rect, cornerRadius, cornerRadius, cellPaint)

                if (value != 0) {
                    textPaint.color = if (value <= 4) 0xFF776E65.toInt() else Color.WHITE
                    textPaint.textSize = textSizeForValue(value)
                    val cx = rect.centerX()
                    val cy = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2
                    canvas.drawText(value.toString(), cx, cy, textPaint)
                }
            }
        }
    }

    private fun textSizeForValue(value: Int): Float {
        val digits = value.toString().length
        val base = cellSize * 0.45f
        return when {
            digits <= 2 -> base
            digits == 3 -> base * 0.8f
            else -> base * 0.62f
        }
    }

    private fun colorForValue(value: Int): Int = when (value) {
        0 -> 0xFFCDC1B4.toInt()
        2 -> 0xFFEEE4DA.toInt()
        4 -> 0xFFEDE0C8.toInt()
        8 -> 0xFFF2B179.toInt()
        16 -> 0xFFF59563.toInt()
        32 -> 0xFFF67C5F.toInt()
        64 -> 0xFFF65E3B.toInt()
        128 -> 0xFFEDCF72.toInt()
        256 -> 0xFFEDCC61.toInt()
        512 -> 0xFFEDC850.toInt()
        1024 -> 0xFFEDC53F.toInt()
        2048 -> 0xFFEDC22E.toInt()
        else -> 0xFF3C3A32.toInt()
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    @Suppress("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event)
    }

    companion object {
        private const val SWIPE_THRESHOLD = 60f
    }
}
