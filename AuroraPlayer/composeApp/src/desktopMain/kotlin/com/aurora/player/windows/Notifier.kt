package com.aurora.player.windows

import java.awt.BasicStroke
import java.awt.Color
import java.awt.Polygon
import java.awt.GradientPaint
import java.awt.RenderingHints
import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.image.BufferedImage

/** Notificações do Windows. O ícone na bandeja só existe depois do primeiro aviso. */
class Notifier(private val appName: String, private val onClick: () -> Unit) {
    private var icon: TrayIcon? = null

    fun notify(title: String, message: String) {
        // Sem bandeja disponível o aviso é apenas omitido; a reprodução não depende dele.
        runCatching {
            if (!SystemTray.isSupported()) return
            val tray = icon ?: TrayIcon(drawIcon(), appName).also {
                it.isImageAutoSize = true
                it.addActionListener { onClick() }
                SystemTray.getSystemTray().add(it)
                icon = it
            }
            tray.displayMessage(title, message, TrayIcon.MessageType.NONE)
        }
    }

    fun close() {
        icon?.let { runCatching { SystemTray.getSystemTray().remove(it) } }
        icon = null
    }

    private fun drawIcon(): BufferedImage {
        val image = BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        // Mesmas proporções do símbolo desenhado pelo Compose (LogoPainter).
        graphics.paint = GradientPaint(0f, 0f, Color(0x3B78F0), 32f, 32f, Color(0x7C3AED))
        val triangle = Polygon(intArrayOf(7, 28, 7), intArrayOf(5, 16, 27), 3)
        graphics.fill(triangle)
        graphics.stroke = BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        graphics.draw(triangle)
        graphics.dispose()
        return image
    }
}
