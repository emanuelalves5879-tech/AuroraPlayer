package com.aurora.player.filesystem

import java.awt.FileDialog
import java.awt.Frame
import javax.swing.JFileChooser
import javax.swing.UIManager

object FileDialogs {
    private const val MEDIA = "*.mp3;*.flac;*.wav;*.aac;*.ogg;*.m4a;*.wma;*.mp4;*.mkv;*.avi;*.mov;*.webm"
    private const val SUBTITLES = "*.srt;*.ass;*.ssa;*.vtt;*.sub"

    fun openMedia(owner: Frame): List<String> = show(owner, "Abrir mídia", MEDIA, multiple = true)

    fun pickFolders(owner: Frame): List<String> {
        runCatching { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()) }
        val chooser = JFileChooser().apply {
            dialogTitle = "Adicionar pasta à biblioteca"
            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
            isMultiSelectionEnabled = true
        }
        if (chooser.showOpenDialog(owner) != JFileChooser.APPROVE_OPTION) return emptyList()
        return chooser.selectedFiles.map { it.absolutePath }
    }

    fun openSubtitle(owner: Frame): String? = show(owner, "Adicionar legenda", SUBTITLES, multiple = false).firstOrNull()

    fun pickImage(owner: Frame): String? =
        show(owner, "Escolher capa", "*.jpg;*.jpeg;*.png;*.webp", multiple = false).firstOrNull()

    private fun show(owner: Frame, title: String, filter: String, multiple: Boolean): List<String> {
        val dialog = FileDialog(owner, title, FileDialog.LOAD)
        dialog.isMultipleMode = multiple
        dialog.file = filter // no Windows, funciona como filtro de extensões
        dialog.isVisible = true
        return dialog.files.map { it.absolutePath }.sorted()
    }
}
