package uz.ashikovalishekov.birinchimobililova

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val board = MutableList(9) { "" }
    private val cells = mutableListOf<Button>()
    private var currentPlayer = "X"
    private var gameOver = false
    private var xWins = 0
    private var oWins = 0
    private var draws = 0

    private lateinit var status: TextView
    private lateinit var xScore: TextView
    private lateinit var drawScore: TextView
    private lateinit var oScore: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        savedInstanceState?.let { state ->
            val savedBoard = state.getStringArrayList(KEY_BOARD)
            if (savedBoard != null && savedBoard.size == 9) {
                for (i in 0 until 9) board[i] = savedBoard[i]
            }
            currentPlayer = state.getString(KEY_CURRENT_PLAYER) ?: "X"
            gameOver = state.getBoolean(KEY_GAME_OVER, false)
            xWins = state.getInt(KEY_X_WINS, 0)
            oWins = state.getInt(KEY_O_WINS, 0)
            draws = state.getInt(KEY_DRAWS, 0)
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            @Suppress("DEPRECATION")
            window.statusBarColor = BG_COLOR
            @Suppress("DEPRECATION")
            window.navigationBarColor = BG_COLOR
        }

        setContentView(createContent())
        syncBoardViews()
        updateScores()
        updateStatus()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList(KEY_BOARD, ArrayList(board))
        outState.putString(KEY_CURRENT_PLAYER, currentPlayer)
        outState.putBoolean(KEY_GAME_OVER, gameOver)
        outState.putInt(KEY_X_WINS, xWins)
        outState.putInt(KEY_O_WINS, oWins)
        outState.putInt(KEY_DRAWS, draws)
    }

    private fun createContent(): View {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(24), dp(22), dp(24))
            setBackgroundColor(BG_COLOR)
        }

        val heading = TextView(this).apply {
            text = "X va 0"
            textSize = 32f
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(TEXT_COLOR)
            gravity = Gravity.CENTER
        }
        content.addView(heading, matchWrap())

        status = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(20))
        }
        content.addView(status, matchWrap())

        val scoreboard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(18))
        }
        xScore = scoreValue()
        drawScore = scoreValue()
        oScore = scoreValue()
        scoreboard.addView(scorePanel("X G'ALABA", xScore), weightedWrap())
        scoreboard.addView(scorePanel("DURANG", drawScore), weightedWrap())
        scoreboard.addView(scorePanel("0 G'ALABA", oScore), weightedWrap())
        content.addView(scoreboard, matchWrap())

        val grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        cells.clear()
        repeat(3) { rowIndex ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            repeat(3) { columnIndex ->
                val index = rowIndex * 3 + columnIndex
                val cell = Button(this).apply {
                    text = ""
                    textSize = 42f
                    setTypeface(Typeface.DEFAULT, Typeface.BOLD)
                    isAllCaps = false
                    setTextColor(TEXT_COLOR)
                    background = roundedBackground(CELL_COLOR, dp(14))
                    contentDescription = cellDescription(index, "bo'sh")
                    setOnClickListener { play(index) }
                }
                cells.add(cell)
                row.addView(cell, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                    setMargins(dp(5), dp(5), dp(5), dp(5))
                })
            }
            grid.addView(row, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            ))
        }
        content.addView(grid, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))

        val reset = Button(this).apply {
            text = "Qayta boshlash"
            textSize = 16f
            isAllCaps = false
            setTextColor(BG_COLOR)
            background = roundedBackground(X_COLOR, dp(12))
            setOnClickListener { resetBoard() }
        }
        content.addView(reset, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(54)
        ).apply {
            topMargin = dp(18)
        })
        return content
    }

    private fun scorePanel(label: String, value: TextView): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        addView(value, matchWrap())
        addView(TextView(this@MainActivity).apply {
            text = label
            textSize = 11f
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(MUTED_COLOR)
            gravity = Gravity.CENTER
            setPadding(0, dp(3), 0, 0)
        }, matchWrap())
    }

    private fun scoreValue() = TextView(this).apply {
        text = "0"
        textSize = 22f
        setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        setTextColor(TEXT_COLOR)
        gravity = Gravity.CENTER
    }

    private fun play(index: Int) {
        if (gameOver || board[index].isNotEmpty()) return

        board[index] = currentPlayer
        applyCellStyle(index, currentPlayer)

        when {
            hasWinner() -> {
                gameOver = true
                if (currentPlayer == "X") xWins++ else oWins++
                updateScores()
            }
            board.none { it.isEmpty() } -> {
                gameOver = true
                draws++
                updateScores()
            }
            else -> currentPlayer = if (currentPlayer == "X") "0" else "X"
        }
        updateStatus()
    }

    private fun hasWinner(): Boolean = WINNING_LINES.any { line ->
        line.all { board[it] == currentPlayer }
    }

    private fun syncBoardViews() {
        for (index in board.indices) {
            val value = board[index]
            if (value.isEmpty()) {
                cells[index].text = ""
                cells[index].setTextColor(TEXT_COLOR)
                cells[index].contentDescription = cellDescription(index, "bo'sh")
            } else {
                applyCellStyle(index, value)
            }
        }
    }

    private fun applyCellStyle(index: Int, value: String) {
        val cell = cells[index]
        cell.text = value
        cell.setTextColor(if (value == "X") X_COLOR else O_COLOR)
        cell.contentDescription = cellDescription(index, value)
    }

    private fun updateScores() {
        xScore.text = xWins.toString()
        drawScore.text = draws.toString()
        oScore.text = oWins.toString()
    }

    private fun updateStatus() {
        status.text = when {
            !gameOver -> "Navbat: $currentPlayer"
            hasWinner() -> "$currentPlayer g'alaba qozondi!"
            else -> "Durang!"
        }
        status.setTextColor(if (currentPlayer == "X") X_COLOR else if (hasWinner() || !gameOver) O_COLOR else TEXT_COLOR)
        cells.forEachIndexed { index, cell ->
            cell.isEnabled = !gameOver && board[index].isEmpty()
            cell.alpha = if (cell.isEnabled) 1f else 0.72f
        }
    }

    private fun resetBoard() {
        board.indices.forEach { index ->
            board[index] = ""
            cells[index].text = ""
            cells[index].setTextColor(TEXT_COLOR)
            cells[index].contentDescription = cellDescription(index, "bo'sh")
            cells[index].isEnabled = true
            cells[index].alpha = 1f
        }
        currentPlayer = "X"
        gameOver = false
        updateStatus()
    }

    private fun cellDescription(index: Int, value: String): String {
        val row = index / 3 + 1
        val column = index % 3 + 1
        return "$row-qator, $column-ustun: $value"
    }

    private fun roundedBackground(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )

    private fun weightedWrap() = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val KEY_BOARD = "board"
        private const val KEY_CURRENT_PLAYER = "current_player"
        private const val KEY_GAME_OVER = "game_over"
        private const val KEY_X_WINS = "x_wins"
        private const val KEY_O_WINS = "o_wins"
        private const val KEY_DRAWS = "draws"

        private val BG_COLOR = Color.rgb(16, 24, 32)
        private val CELL_COLOR = Color.rgb(31, 44, 52)
        private val TEXT_COLOR = Color.rgb(245, 247, 244)
        private val MUTED_COLOR = Color.rgb(157, 173, 176)
        private val X_COLOR = Color.rgb(83, 224, 180)
        private val O_COLOR = Color.rgb(243, 166, 107)

        private val WINNING_LINES = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
    }
}
