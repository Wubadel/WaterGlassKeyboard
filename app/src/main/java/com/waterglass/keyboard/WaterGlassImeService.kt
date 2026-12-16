package com.waterglass.keyboard

import android.inputmethodservice.InputMethodService
import android.view.View

class WaterGlassImeService : InputMethodService() {
    private lateinit var keyboard: GlassKeyboardView

    override fun onCreateInputView(): View {
        keyboard = GlassKeyboardView(this) { key ->
            val ic = currentInputConnection ?: return@GlassKeyboardView
            when (key) {
                GlassKeyboardView.KEY_DELETE -> ic.deleteSurroundingText(1, 0)
                GlassKeyboardView.KEY_ENTER -> ic.commitText("\n", 1)
                GlassKeyboardView.KEY_SPACE -> ic.commitText(" ", 1)
                GlassKeyboardView.KEY_SHIFT -> keyboard.toggleShift()
                GlassKeyboardView.KEY_SYMBOLS -> keyboard.toggleSymbols()
                GlassKeyboardView.KEY_DONE -> requestHideSelf(0)
                else -> ic.commitText(key, 1)
            }
        }
        return keyboard
    }

    override fun onStartInputView(info: android.view.inputmethod.EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (::keyboard.isInitialized) keyboard.resetModes()
    }
}
