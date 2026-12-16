package com.waterglass.keyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import kotlin.math.max
import kotlin.math.min

class GlassKeyboardView(context: Context, private val onKey: (String) -> Unit) : View(context) {
    companion object {
        const val KEY_DELETE = "__DELETE__"
        const val KEY_ENTER = "__ENTER__"
        const val KEY_SPACE = "__SPACE__"
        const val KEY_SHIFT = "__SHIFT__"
        const val KEY_SYMBOLS = "__SYMBOLS__"
        const val KEY_DONE = "__DONE__"
    }

    private data class Key(val label: String, val value: String, val weight: Float = 1f)
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = dp(1.1f) }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF111820.toInt()
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
    private var shifted = false
    private var symbols = false
    private var pressedIndex = -1
    private var keyRects: List<Pair<RectF, Key>> = emptyList()
    private val rowsLetters = listOf(
        listOf("q","w","e","r","t","y","u","i","o","p"),
        listOf("a","s","d","f","g","h","j","k","l"),
        listOf("shift","z","x","c","v","b","n","m","delete"),
        listOf("?123",",","space",".","enter")
    )
    private val rowsSymbols = listOf(
        listOf("1","2","3","4","5","6","7","8","9","0"),
        listOf("@","#","$","%","&","-","+","(",")"),
        listOf("=/<","*","\"","'",":",";","!","?","delete"),
        listOf("ABC",",","space",".","enter")
    )

    fun toggleShift() { shifted = !shifted; invalidate() }
    fun toggleSymbols() { symbols = !symbols; shifted = false; invalidate() }
    fun resetModes() { shifted = false; symbols = false; invalidate() }

    private fun dp(v: Float) = v * resources.displayMetrics.density

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(w, dp(258f).toInt())
    }

    private fun keysForRow(row: List<String>): List<Key> = row.map { token ->
        when (token) {
            "shift" -> Key("⇧", KEY_SHIFT, 1.35f)
            "delete" -> Key("⌫", KEY_DELETE, 1.35f)
            "?123" -> Key("?123", KEY_SYMBOLS, 1.45f)
            "ABC" -> Key("ABC", KEY_SYMBOLS, 1.45f)
            "space" -> Key("", KEY_SPACE, 4.2f)
            "enter" -> Key("↵", KEY_ENTER, 1.45f)
            else -> Key(if (!symbols && shifted) token.uppercase() else token, token, 1f)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val rows = if (symbols) rowsSymbols else rowsLetters
        val pad = dp(7f)
        val gapX = dp(5f)
        val gapY = dp(9f)
        val rowH = (height - pad * 2 - gapY * 3) / 4f
        val all = mutableListOf<Pair<RectF, Key>>()
        rows.forEachIndexed { r, row ->
            val keys = keysForRow(row)
            val totalWeight = keys.sumOf { it.weight.toDouble() }.toFloat()
            val available = width - pad * 2 - gapX * (keys.size - 1)
            var x = pad + if (r == 1) dp(12f) else 0f
            val usable = available - if (r == 1) dp(24f) else 0f
            keys.forEachIndexed { i, key ->
                val kw = usable * key.weight / totalWeight
                val rect = RectF(x, pad + r * (rowH + gapY), x + kw, pad + r * (rowH + gapY) + rowH)
                all.add(rect to key)
                drawGlassKey(canvas, rect, key.label, pressedIndex == all.lastIndex)
                x += kw + gapX
            }
        }
        keyRects = all
    }

    private fun drawGlassKey(canvas: Canvas, rect: RectF, label: String, pressed: Boolean) {
        val radius = dp(11f)
        val path = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }
        fill.style = Paint.Style.FILL
        fill.shader = LinearGradient(rect.left, rect.top, rect.left, rect.bottom,
            intArrayOf(if (pressed) 0xA8FFFFFF.toInt() else 0x76FFFFFF.toInt(),
                0x38DDF7FF, 0x52FFFFFF), null, Shader.TileMode.CLAMP)
        canvas.drawPath(path, fill)
        fill.shader = null
        // Fine cool edge and inner highlight create a clear, water-like glass surface.
        stroke.color = 0xAFFFFFFF.toInt()
        canvas.drawPath(path, stroke)
        val inner = RectF(rect.left + dp(2f), rect.top + dp(2f), rect.right - dp(2f), rect.bottom - dp(2f))
        stroke.color = 0x3978B8C8
        canvas.drawRoundRect(inner, dp(9f), dp(9f), stroke)
        fill.style = Paint.Style.FILL
        fill.color = 0x55FFFFFF
        canvas.drawRoundRect(rect.left + dp(5f), rect.top + dp(3f), rect.right - dp(5f), rect.top + dp(5f), dp(2f), dp(2f), fill)
        if (label.isNotEmpty()) {
            text.color = 0xFF101820.toInt()
            text.textSize = dp(if (label.length > 2) 13f else 20f)
            val baseline = rect.centerY() - (text.ascent() + text.descent()) / 2
            canvas.drawText(label, rect.centerX(), baseline, text)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                pressedIndex = keyRects.indexOfFirst { it.first.contains(event.x, event.y) }
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP -> {
                val idx = keyRects.indexOfFirst { it.first.contains(event.x, event.y) }
                if (idx >= 0) {
                    val value = keyRects[idx].second.value
                    onKey(value)
                    if (value != KEY_SHIFT && value != KEY_SYMBOLS && shifted && !symbols) shifted = false
                }
                pressedIndex = -1
                invalidate()
                return true
            }
            MotionEvent.ACTION_CANCEL -> { pressedIndex = -1; invalidate(); return true }
        }
        return true
    }
}
