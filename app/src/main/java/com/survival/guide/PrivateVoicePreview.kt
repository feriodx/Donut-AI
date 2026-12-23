package com.survival.guide

import android.app.Activity
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import java.io.File
import java.util.concurrent.Executors

// Private reference storage and playback only; no synthesis or network upload.
class PrivateVoicePreview(private val activity: Activity) {
    companion object { const val PICK_REQUEST = 8241 }
    private val file get() = File(activity.filesDir, "voice-reference.wav")
    private val temp get() = File(activity.filesDir, "voice-reference.tmp")
    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    @Volatile private var closed = false
    fun exists() = file.isFile && file.length() > 44
    private fun message(s: String) {
        main.post { if (!closed) Toast.makeText(activity, s, Toast.LENGTH_LONG).show() }
    }
    fun pick() {
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "audio/*"
            }
            activity.startActivityForResult(intent, PICK_REQUEST)
        } catch (_: Exception) { message("No audio file picker available") }
    }
    fun onPicked(result: Int, uri: Uri?) {
        if (result != Activity.RESULT_OK || uri == null || closed) return
        worker.execute {
            try {
                val input = activity.contentResolver.openInputStream(uri) ?: error("No file")
                input.use { source ->
                    temp.outputStream().use { out ->
                        val buf = ByteArray(8192)
                        var total = 0L
                        while (true) {
                            val n = source.read(buf)
                            if (n < 0) break
                            total += n
                            require(total <= 20L * 1024 * 1024)
                            out.write(buf, 0, n)
                        }
                    }
                }
                val header = ByteArray(12)
                temp.inputStream().use { require(it.read(header) == 12) }
                require(String(header, 0, 4, Charsets.US_ASCII) == "RIFF" &&
                    String(header, 8, 4, Charsets.US_ASCII) == "WAVE" && temp.length() > 44)
                require(temp.renameTo(file))
                message("Voice sample saved privately. Reopen Voice-over settings.")
            } catch (_: Exception) {
                temp.delete()
                message("Import failed. Select a WAV file under 20 MB.")
            }
        }
    }
    fun play() {
        if (!exists()) { message("Import a WAV sample first"); return }
        if (!VoiceSafetyGate(activity).canStart()) { message("Device busy or warm. Try later."); return }
        stop()
        try {
            val p = MediaPlayer()
            player = p
            p.setDataSource(file.absolutePath)
            p.setOnPreparedListener { if (player === it && !closed) it.start() }
            p.setOnCompletionListener { if (player === it) stop() }
            p.setOnErrorListener { _, _, _ -> stop(); message("Cannot play this WAV"); true }
            p.prepareAsync()
        } catch (_: Exception) { stop(); message("Cannot play this WAV") }
    }
    fun stop() {
        player?.release()
        player = null
    }
    fun close() {
        closed = true
        stop()
        worker.shutdown()
    }
}
