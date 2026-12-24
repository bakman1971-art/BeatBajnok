package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.Song

enum class MusicService(val label: String) {
    YOUTUBE("YouTube"),
    SPOTIFY("Spotify"),
    APPLE_MUSIC("Apple Music")
}

object MusicLauncher {
    fun launch(context: Context, song: Song, service: MusicService, preferKaraoke: Boolean) {
        val query = if (preferKaraoke) {
            "${song.audioRef} instrumental karaoke"
        } else {
            song.audioRef
        }
        val encoded = Uri.encode(query)

        val uri = when (service) {
            MusicService.YOUTUBE -> Uri.parse("https://music.youtube.com/search?q=$encoded")
            MusicService.SPOTIFY -> Uri.parse("spotify:search:$encoded")
            MusicService.APPLE_MUSIC -> Uri.parse("https://music.apple.com/search?term=$encoded")
        }

        val fallbackWebUri = when (service) {
            MusicService.YOUTUBE -> Uri.parse("https://www.youtube.com/results?search_query=$encoded")
            MusicService.SPOTIFY -> Uri.parse("https://open.spotify.com/search/$encoded")
            MusicService.APPLE_MUSIC -> Uri.parse("https://music.apple.com/search?term=$encoded")
        }

        try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            try {
                val webIntent = Intent(Intent.ACTION_VIEW, fallbackWebUri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(webIntent)
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    "Nem található lejátszó vagy böngésző a készüléken.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
