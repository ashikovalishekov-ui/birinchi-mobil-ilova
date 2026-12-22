package uz.ashikovalishekov.birinchimobililova

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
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
        window.statusBarColor = Color.rgb(16, 24, 32)
        window.navigationBarColor = Color.rgb(16, 24, 32)
        setContentView(createContent())
        updateStatus()
    }

    private fun createContent(): View {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(18), dp(22), dp(18))
            setBackgroundColor(Color.rgb(16, 24, 32))
        }

        val heading = TextView(this).apply {
            text = "X va 0"
            textSize = 32f
            setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            setTextColor(Color.rgb(245, 247, 244))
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
        }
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
                    setTextColor(Color.rgb(245, 247, 244))
                    background = roundedBackground(Color.rgb(31, 44, 52), dp(14))
                    contentDescription = cellDescription(index, "bo'sh")
                    setOnClickListener { play(index) }
                }
                cells.add(cell)
                row.addView(cell, LinearLayout.LayoutParams(0, 0, 1f).apply {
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
            setTextColor(Color.rgb(16, 24, 32))
            background = roundedBackground(Color.rgb(83, 224, 180), dp(12))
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
            setTextColor(Color.rgb(157, 173, 176))
            gravity = Gravity.CENTER
            setPadding(0, dp(3), 0, 0)
        }, matchWrap())
    }

    private fun scoreValue() = TextView(this).apply {
        text = "0"
        textSize = 22f
        setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        setTextColor(Color.rgb(245, 247, 244))
        gravity = Gravity.CENTER
    }

    private fun play(index: Int) {
        if (gameOver || board[index].isNotEmpty()) return

        board[index] = currentPlayer
        cells[index].text = currentPlayer
        cells[index].setTextColor(if (currentPlayer == "X") {
            Color.rgb(83, 224, 180)
        } else {
            Color.rgb(243, 166, 107)
        })
        cells[index].contentDescription = cellDescription(index, currentPlayer)

        when {
            hasWinner() -> {
                gameOver = true
                if (currentPlayer == "X") {
                    xWins++
                    xScore.text = xWins.toString()
                } else {
                    oWins++
                    oScore.text = oWins.toString()
                }
            }
            board.none { it.isEmpty() } -> {
                gameOver = true
                draws++
                drawScore.text = draws.toString()
            }
            else -> currentPlayer = if (currentPlayer == "X") "0" else "X"
        }
        updateStatus()
    }

    private fun hasWinner(): Boolean {
        val winningLines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        return winningLines.any { line ->
            line.all { board[it] == currentPlayer }
        }
    }

    private fun updateStatus() {
        status.text = when {
            !gameOver -> "Navbat: $currentPlayer"
            hasWinner() -> "$currentPlayer g'alaba qozondi!"
            else -> "Durang!"
        }
        status.setTextColor(when {
            !gameOver && currentPlayer == "X" -> Color.rgb(83, 224, 180)
            !gameOver -> Color.rgb(243, 166, 107)
            hasWinner() && currentPlayer == "X" -> Color.rgb(83, 224, 180)
            hasWinner() -> Color.rgb(243, 166, 107)
            else -> Color.rgb(245, 247, 244)
        })
        cells.forEachIndexed { index, cell ->
            cell.isEnabled = !gameOver && board[index].isEmpty()
            cell.alpha = if (cell.isEnabled) 1f else 0.72f
        }
    }

    private fun resetBoard() {
        board.indices.forEach { index ->
            board[index] = ""
            cells[index].text = ""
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
}
