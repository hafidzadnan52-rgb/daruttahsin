package com.example.utils

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import java.io.File

class AudioHelper(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var player: MediaPlayer? = null

    fun startRecording(): Boolean {
        stopRecording()
        return runCatching {
            val dir = File(context.cacheDir, "recordings").apply { mkdirs() }
            val out = File(dir, "ziyadah_${System.currentTimeMillis()}.m4a")
            currentFile = out
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(22050)
                setOutputFile(out.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            true
        }.getOrElse {
            recorder = null
            false
        }
    }

    fun stopRecording(): String? {
        val mr = recorder ?: return null
        recorder = null
        return runCatching {
            mr.stop()
            mr.release()
            val file = currentFile ?: return null
            val bytes = file.readBytes()
            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            "data:audio/mp4;base64,$encoded"
        }.getOrElse {
            runCatching { mr.release() }
            null
        }
    }

    fun playAudioUrl(audioUrl: String, onFinished: () -> Unit = {}) {
        stopPlayback()
        runCatching {
            val file = if (audioUrl.startsWith("data:audio")) {
                val idx = audioUrl.indexOf(',')
                val raw = Base64.decode(audioUrl.substring(idx + 1), Base64.DEFAULT)
                File(context.cacheDir, "play_${audioUrl.hashCode()}.m4a").apply { writeBytes(raw) }
            } else null

            val mp = MediaPlayer().apply {
                if (file != null) {
                    setDataSource(file.absolutePath)
                } else {
                    setDataSource(audioUrl)
                }
                setOnCompletionListener {
                    stopPlayback()
                    onFinished()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlayback()
                    onFinished()
                    true
                }
                prepare()
                start()
            }
            player = mp
        }.onFailure {
            onFinished()
        }
    }

    fun stopPlayback() {
        runCatching {
            player?.stop()
            player?.release()
        }
        player = null
    }
}
