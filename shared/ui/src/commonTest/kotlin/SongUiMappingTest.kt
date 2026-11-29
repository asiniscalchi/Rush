/*
 * Copyright (C) 2026  Shubham Gorai
 * Copyright (C) 2026  Alessandro Siniscalchi
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.shub39.rush.shared.ui.lyrics

import com.shub39.rush.shared.core.dataclasses.Song
import com.shub39.rush.shared.core.interfaces.CorrectionSearchResult.LineSyncedLyricsSearchResult
import kotlin.test.Test
import kotlin.test.assertEquals

class SongUiMappingTest {
    private val song =
        Song(
            id = 1,
            title = "Title",
            artists = "Artist",
            lyrics = "",
            album = null,
            sourceUrl = "",
            artUrl = null,
            geniusLyrics = null,
            syncedLyrics =
                """
                [ar:Artist]
                [offset:0]
                [00:00.00]
                [00:01.00] First line
                [00:02.00]
                [00:03.00][00:06.00] Chorus [line]
                [00:04] Middle line
                [00:05.00]<00:05.00>Enhanced <00:05.25> line
                [00:06] Last line
                [00:07.00]
                """
                    .trimIndent(),
            ttmlLyrics = null,
            dateAdded = 0,
        )

    @Test
    fun usesPlainLyricsWhenAvailable() {
        val mapped = song.copy(lyrics = "Already plain").toSongUi()
        assertEquals(listOf("Already plain"), mapped.lyrics.map { it.value })
    }

    @Test
    fun readsTimestampedLyricsWhenPlainLyricsAreMissing() {
        for (plain in listOf("", "  \n ")) {
            val mapped = song.copy(lyrics = plain).toSongUi()
            assertEquals(
                listOf(
                    "First line",
                    "",
                    "Chorus [line]",
                    "Middle line",
                    "Enhanced line",
                    "Chorus [line]",
                    "Last line",
                ),
                mapped.lyrics.map { it.value },
            )
        }
    }

    @Test
    fun readerLyricsUsesPlainLyricsWhenAvailable() {
        val result =
            LineSyncedLyricsSearchResult(
                lineSyncedLyrics = requireNotNull(song.syncedLyrics),
                plainLyrics = "First plain line\nSecond plain line",
                title = song.title,
                artist = song.artists,
            )

        assertEquals(listOf("First plain line", "Second plain line"), result.readerLyrics().lines())
    }

    @Test
    fun readerLyricsConvertsTimestampedLyricsWhenPlainLyricsAreBlank() {
        val result =
            LineSyncedLyricsSearchResult(
                lineSyncedLyrics = requireNotNull(song.syncedLyrics),
                plainLyrics = "  \n ",
                title = song.title,
                artist = song.artists,
            )

        assertEquals(
            listOf(
                "First line",
                "",
                "Chorus [line]",
                "Middle line",
                "Enhanced line",
                "Chorus [line]",
                "Last line",
            ),
            result.readerLyrics().lines(),
        )
    }
}
