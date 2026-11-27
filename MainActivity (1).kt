package com.personal.moycalculator

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.math.BigDecimal
import java.math.RoundingMode

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 11, 18)
    private val card = Color.rgb(22, 24, 36)
    private val key = Color.rgb(31, 34, 49)
    private val keyAlt = Color.rgb(43, 46, 65)
    private val orange = Color.rgb(255, 151, 66)
    private val pink = Color.rgb(255, 91, 145)
    private val cyan = Color.rgb(104, 214, 230)
    private val white = Color.WHITE
    private val muted = Color.rgb(153, 160, 181)

    private lateinit var expressionView: TextView
    private lateinit var resultView: TextView
    private var current = "0"
    private var stored: Double? = null
    private var pending: String? = null
    private var startNew = false
    private var expression = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildScreen()
        refresh()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(10))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(17, 19, 34), bg, Color.rgb(22, 14, 29))
            )
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        brand.addView(TextView(this).apply {
            text = "CALCULATOR"
            textSize = 12f
            letterSpacing = 0.22f
            setTextColor(cyan)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        })
        brand.addView(TextView(this).apply {
            text = "Мой калькулятор"
            textSize = 22f
            setTextColor(white)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        })
        top.addView(brand)
        top.addView(TextView(this).apply {
            text = "✦"
            textSize = 28f
            setTextColor(orange)
            gravity = Gravity.CENTER
            background = circle(Color.rgb(54, 38, 48))
        }, LinearLayout.LayoutParams(dp(48), dp(48)))
        root.addView(top, LinearLayout.LayoutParams(-1, dp(68)))

        val display = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM or Gravity.END
            setPadding(dp(22), dp(18), dp(22), dp(20))
            background = rounded(card, 28, Color.rgb(52, 55, 78), dp(1))
        }
        val hint = TextView(this).apply {
            text = "ВАШ РЕЗУЛЬТАТ"
            textSize = 10f
            letterSpacing = 0.18f
            setTextColor(muted)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.END
        }
        expressionView = TextView(this).apply {
            textSize = 17f
            setTextColor(muted)
            gravity = Gravity.END
            maxLines = 1
        }
        resultView = TextView(this).apply {
            textSize = 50f
            setTextColor(white)
            gravity = Gravity.END
            maxLines = 1
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        }
        display.addView(hint, LinearLayout.LayoutParams(-1, dp(22)))
        display.addView(expressionView, LinearLayout.LayoutParams(-1, dp(34)))
        display.addView(resultView, LinearLayout.LayoutParams(-1, dp(72)))
        val displayParams = LinearLayout.LayoutParams(-1, 0, 1f)
        displayParams.topMargin = dp(18)
        displayParams.bottomMargin = dp(18)
        root.addView(display, displayParams)

        val rows = listOf(
            listOf("AC", "±", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("⌫", "0", ".", "=")
        )
        rows.forEachIndexed { index, row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEach { label ->
                val isOperator = label in listOf("÷", "×", "−", "+", "=")
                val isUtility = label in listOf("AC", "±", "%", "⌫")
                val button = Button(this).apply {
                    text = label
                    textSize = if (label.length > 1) 16f else 23f
                    isAllCaps = false
                    setTextColor(if (isOperator) Color.WHITE else if (isUtility) cyan else white)
                    typeface = Typeface.create("sans-serif", Typeface.BOLD)
                    background = when (label) {
                        "=" -> gradient(intArrayOf(orange, pink), 22)
                        "÷", "×", "−", "+" -> rounded(Color.rgb(83, 55, 75), 22)
                        "AC", "±", "%", "⌫" -> rounded(keyAlt, 22)
                        else -> rounded(key, 22)
                    }
                    stateListAnimator = null
                    setPadding(0, 0, 0, 0)
                    setOnClickListener { press(label) }
                }
                val p = LinearLayout.LayoutParams(0, 0, 1f)
                p.height = dp(if (index == 4) 66 else 68)
                p.setMargins(dp(4), dp(4), dp(4), dp(4))
                line.addView(button, p)
            }
            root.addView(line, LinearLayout.LayoutParams(-1, dp(76)))
        }

        root.addView(TextView(this).apply {
            text = "●  SIMPLE  •  SMART  •  BEAUTIFUL"
            textSize = 9f
            letterSpacing = 0.12f
            setTextColor(muted)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(28)))
        setContentView(root)
    }

    private fun rounded(color: Int, radius: Int, stroke: Int = Color.TRANSPARENT, strokeWidth: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (strokeWidth > 0) setStroke(strokeWidth, stroke)
        }

    private fun circle(color: Int): GradientDrawable =
        GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(color) }

    private fun gradient(colors: IntArray, radius: Int): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors).apply {
            cornerRadius = dp(radius).toFloat()
        }

    private fun press(keyPressed: String) {
        when (keyPressed) {
            "AC" -> {
                current = "0"; stored = null; pending = null
                expression = ""; startNew = false
            }
            "⌫" -> {
                if (startNew || current == "Ошибка") {
                    current = "0"; startNew = false
                } else {
                    current = if (current.length > 1) current.dropLast(1) else "0"
                    if (current == "-") current = "0"
                }
            }
            "±" -> if (current != "0" && current != "Ошибка") {
                current = if (current.startsWith("-")) current.drop(1) else "-$current"
            }
            "%" -> current.toDoubleOrNull()?.let { current = fmt(it / 100.0) }
            "." -> {
                if (startNew || current == "Ошибка") {
                    current = "0."; startNew = false
                } else if (!current.contains(".")) current += "."
            }
            "=" -> perform()
            "+", "−", "×", "÷" -> {
                if (pending != null && !startNew) perform()
                stored = current.toDoubleOrNull()
                pending = keyPressed
                expression = "$current $keyPressed"
                startNew = true
            }
            else -> if (keyPressed.length == 1 && keyPressed[0].isDigit()) {
                if (startNew || current == "Ошибка" || current == "0") {
                    current = keyPressed; startNew = false
                } else if (current.length < 15) current += keyPressed
            }
        }
        refresh()
    }

    private fun perform() {
        val a = stored ?: return
        val b = current.toDoubleOrNull() ?: return
        val op = pending ?: return
        val answer = when (op) {
            "+" -> a + b
            "−" -> a - b
            "×" -> a * b
            "÷" -> if (b == 0.0) Double.NaN else a / b
            else -> b
        }
        expression = "${fmt(a)} $op ${fmt(b)} ="
        current = fmt(answer)
        stored = null
        pending = null
        startNew = true
    }

    private fun fmt(value: Double): String {
        if (!value.isFinite()) return "Ошибка"
        return try {
            BigDecimal.valueOf(value).setScale(8, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString().take(15)
        } catch (_: Exception) { "Ошибка" }
    }

    private fun refresh() {
        if (::resultView.isInitialized) {
            expressionView.text = expression
            resultView.text = current
            resultView.textSize = if (current.length > 10) 34f else 50f
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()
}
