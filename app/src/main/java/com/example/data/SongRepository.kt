package com.example.data

import android.content.Context
import com.example.R
import org.json.JSONArray

class SongRepository(private val context: Context) {

    fun loadSongs(): List<Song> {
        val result = ArrayList<Song>(1000)
        result.addAll(parseRawArray(R.raw.songs_hu))
        result.addAll(parseRawArray(R.raw.songs_int))
        return result
    }

    private fun parseRawArray(resId: Int): List<Song> {
        val rawJson = context.resources.openRawResource(resId)
            .bufferedReader()
            .use { it.readText() }

        val array = JSONArray(rawJson)
        val result = ArrayList<Song>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val tagsArray = obj.optJSONArray("tags")
            val tags = buildList {
                if (tagsArray != null) {
                    for (j in 0 until tagsArray.length()) {
                        add(tagsArray.getString(j))
                    }
                }
            }
            result.add(
                Song(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    artist = obj.getString("artist"),
                    year = obj.getInt("year"),
                    decade = obj.getInt("decade"),
                    tags = tags,
                    audioRef = obj.optString("audioRef", "${obj.getString("artist")} ${obj.getString("title")}"),
                    hint = obj.optString("hint", "Figyeld a hangszerelést és a korszak hangzását!")
                )
            )
        }
        return result
    }

    fun filterForConfig(allSongs: List<Song>, config: GameConfig): List<Song> {
        return allSongs.filter { song ->
            val originMatches = when (config.origin) {
                DeckOrigin.MIXED -> true
                DeckOrigin.HUNGARIAN -> song.isHungarian
                DeckOrigin.INTERNATIONAL -> !song.isHungarian
            }
            val decadeMatches = config.selectedDecades.isEmpty() || config.selectedDecades.contains(song.decade)
            originMatches && decadeMatches
        }.shuffled()
    }
}
