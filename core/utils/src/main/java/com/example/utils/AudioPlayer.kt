package com.example.utils

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import java.io.IOException

class AudioPlayer(
    private val context: Context
) {
    private val player = ExoPlayer.Builder(context)
        .setAudioAttributes(AudioAttributes.DEFAULT, true)
        .setHandleAudioBecomingNoisy(true)
        //.setWakeMode(C.WAKE_MODE_LOCAL)
        .build()

    val isPlaying: Boolean
        get() = player.isPlaying

    fun playFromAssets(assetFileName: String) {
        try {
            val uri = Uri.parse("file:///android_asset/$assetFileName")
            val mediaItem = MediaItem.Builder()
                .setUri(uri)
                .setMediaId(assetFileName)
                .build()

            player.setMediaItem(mediaItem)
            player.prepare()
            player.repeatMode = ExoPlayer.REPEAT_MODE_ONE
            player.playWhenReady = true
        }catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun pause() {
        if(isPlaying) {
            player.pause()
        }
    }

    fun stop() {
        if(isPlaying) {
            player.stop()
        }
    }

    fun release() {

        player.release()
    }

    companion object {
        enum class AUDIO(val fileName: String) {
            AUDIO1("Fate's Chime.mp3"),
            AUDIO2("Mystery Bell.mp3"),
            AUDIO3("Number Reveal")
        }
    }
}