package com.aurora.player.windows

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import java.awt.Window

@Suppress("FunctionName")
private interface Dwm : Library {
    fun DwmSetWindowAttribute(hwnd: Pointer, attribute: Int, value: IntByReference, size: Int): Int
}

private const val USE_DARK_MODE = 20
private const val CAPTION_COLOR = 35

/** Pinta a barra de título do Windows 11 com a cor do aplicativo. */
fun applyTitleBar(window: Window, dark: Boolean) {
    runCatching {
        val dwm = Native.load("dwmapi", Dwm::class.java)
        val hwnd = Native.getComponentPointer(window)
        dwm.DwmSetWindowAttribute(hwnd, USE_DARK_MODE, IntByReference(if (dark) 1 else 0), 4)
        // COLORREF usa a ordem 0x00BBGGRR.
        dwm.DwmSetWindowAttribute(hwnd, CAPTION_COLOR, IntByReference(if (dark) 0x002B1610 else 0x00FBF4F1), 4)
    }
}
