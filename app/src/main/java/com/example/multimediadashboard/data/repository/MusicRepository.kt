package com.pkg.multimediadashboard.data.repository

import com.pkg.multimediadashboard.data.model.Song

class MusicRepository {

    fun getSongs(): List<Song> = listOf(
        Song(1,  "Midnight Drive",      "The Weeknd",         "After Hours",       253_000L, 0xFF6A0DAD),
        Song(2,  "Blinding Lights",     "The Weeknd",         "After Hours",       200_000L, 0xFF4A0E8F),
        Song(3,  "Thunder Road",        "Bruce Springsteen",  "Born to Run",       295_000L, 0xFFB8380B),
        Song(4,  "Highway to Hell",     "AC/DC",              "Highway to Hell",   208_000L, 0xFF8B0000),
        Song(5,  "Fast Car",            "Tracy Chapman",      "Tracy Chapman",     296_000L, 0xFF006400),
        Song(6,  "Drive",               "The Cars",           "Heartbeat City",    228_000L, 0xFF00008B),
        Song(7,  "Running Down a Dream","Tom Petty",          "Full Moon Fever",   274_000L, 0xFF8B6914),
        Song(8,  "Life is a Highway",   "Tom Cochrane",       "Mad Mad World",     269_000L, 0xFF014421),
        Song(9,  "Born to Run",         "Bruce Springsteen",  "Born to Run",       270_000L, 0xFF7B2D00),
        Song(10, "Radar Love",          "Golden Earring",     "Moontan",           382_000L, 0xFF1A237E),
    )
}
