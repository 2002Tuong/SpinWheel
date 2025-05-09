package com.example.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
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

    init {
        count++
        Log.d("xxx", "AudioPlayer init $count")
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                super.onPlaybackStateChanged(playbackState)
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        Log.d("xxx", "STATE_BUFFERING")
                    }

                    Player.STATE_READY -> {
                        Log.d("xxx", "STATE_READY")
                    }

                    Player.STATE_ENDED -> {
                        Log.d("xxx", "STATE_ENDED")
                    }

                    Player.STATE_IDLE -> {
                        Log.d("xxx", "STATE_IDLE")
                    }
                }
            }
        })
    }


    val isPlaying: Boolean
        get() = player.isPlaying

    private fun prepareFile(assetFileName: String) {
        try {
            val uri = Uri.parse("file:///android_asset/$assetFileName")
            val mediaItem = MediaItem.Builder()
                .setUri(uri)
                .setMediaId(assetFileName)
                .build()

            player.setMediaItem(mediaItem)
            player.prepare()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun playRepeat(assetFileName: String) {
        prepareFile(assetFileName)
        try {
            player.repeatMode = ExoPlayer.REPEAT_MODE_ONE
            player.playWhenReady = true
        }catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun play() {
        if (!isPlaying) {
            player.prepare()
            player.play()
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

    private fun playOnetime(assetFileName: String) {
        prepareFile(assetFileName)
        try {
            player.repeatMode = ExoPlayer.REPEAT_MODE_OFF
            player.playWhenReady = true
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun playSpinAudio() {
        playOnetime(AUDIO.AUDIO4.fileName)
    }

    fun playSpinResultAudio() {
        stop()
        playOnetime(AUDIO.AUDIO5.fileName)
    }

    fun playTouchGameResultAudio() {
        playOnetime(AUDIO.AUDIO6.fileName)
    }

    companion object {
        var count = 0
        enum class AUDIO(val fileName: String) {
            AUDIO1("Fate's Chime.mp3"),
            AUDIO2("Mystery Bell.mp3"),
            AUDIO3("Number Reveal.mp3"),
            AUDIO4("spinning_sound.mp3"),
            AUDIO5("spinning_result.mp3"),
            AUDIO6("main_result.mp3")
        }
    }
}