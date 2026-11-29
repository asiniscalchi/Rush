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

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.core.dataclasses.Song
import com.shub39.rush.shared.core.dataclasses.SongUi
import com.shub39.rush.shared.core.enums.LyricsAlignment
import com.shub39.rush.shared.core.enums.LyricsBackground
import com.shub39.rush.shared.core.interfaces.CorrectionSearchResult
import com.shub39.rush.shared.core.util.TTMLParser
import com.shub39.rush.shared.ui.component.ArtFromUrl

@Composable expect fun ManageSystemBars(fullscreen: Boolean)

fun breakLyrics(lyrics: String): List<Map.Entry<Int, String>> {
    if (lyrics.isEmpty()) return emptyList()
    val lines = lyrics.lines()
    val map = mutableMapOf<Int, String>()
    for (i in lines.indices) {
        map[i] = lines[i].trim()
    }
    return map.entries.toList()
}

fun updateSelectedLines(
    selectedLines: Map<Int, String>,
    key: Int,
    value: String,
): Map<Int, String> {
    return if (!selectedLines.contains(key)) {
        selectedLines.plus(key to value)
    } else {
        selectedLines.minus(key)
    }
}

@Composable
fun getCardColors(state: LyricsPageState): Pair<Color, Color> {
    val cardBackground by
        animateColorAsState(
            targetValue =
                when (state.cardColors) {
                    MUTED -> Color(state.extractedColors.cardBackgroundMuted)
                    CUSTOM -> Color(state.mCardBackground)
                    VIBRANT -> Color(state.extractedColors.cardBackgroundDominant)
                },
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
            label = "cardBackground",
        )
    val cardContent by
        animateColorAsState(
            targetValue =
                when (state.cardColors) {
                    MUTED -> Color(state.extractedColors.cardContentMuted)
                    CUSTOM -> Color(state.mCardContent)
                    VIBRANT -> Color(state.extractedColors.cardContentDominant)
                },
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
            label = "cardContent",
        )
    return Pair(cardBackground.copy(alpha = 1f), cardContent.copy(alpha = 1f))
}

fun LyricsAlignment.toTransformOrigin(): TransformOrigin {
    return when (this) {
        START -> TransformOrigin(0f, 0.5f)
        CENTER -> TransformOrigin(0.5f, 0.5f)
        END -> TransformOrigin(1f, 0.5f)
    }
}

@Composable
fun BoxScope.ApplyLyricsBackground(
    background: LyricsBackground,
    artUrl: String?,
    cardBackground: Color,
) {
    when (background) {
        ALBUM_ART -> {
            ArtFromUrl(imageUrl = artUrl, modifier = Modifier.blur(80.dp).matchParentSize())

            Box(
                modifier =
                    Modifier.matchParentSize().background(color = cardBackground.copy(alpha = 0.5f))
            )
        }

        SOLID_COLOR -> {
            Box(modifier = Modifier.matchParentSize().background(cardBackground))
        }
    }
}

private val lrcTimestamp = Regex("""\[(\d+):(\d{2})(?:[.:](\d+))?\]""")
private val lrcWordTimestamp = Regex("""<\d+:\d{2}(?:[.:]\d+)?>""")
private val repeatedSpaces = Regex(" {2,}")

private fun String.toPlainLyrics(): String =
    lineSequence()
        .flatMap { line ->
            val text = line.replace(lrcTimestamp, "").trim()
            val plainText =
                if (lrcWordTimestamp.containsMatchIn(text)) {
                    text.replace(lrcWordTimestamp, "").replace(repeatedSpaces, " ").trim()
                } else {
                    text
                }
            lrcTimestamp.findAll(line).map { match ->
                val (minutes, seconds, fraction) = match.destructured
                val time = minutes.toDouble() * 60 + "$seconds.$fraction".toDouble()
                time to plainText
            }
        }
        .sortedBy { it.first }
        .joinToString("\n") { it.second }
        .trim()

internal fun CorrectionSearchResult.readerLyrics(): String =
    when (this) {
        is CorrectionSearchResult.PlainLyricsSearchResult -> plainLyrics
        is CorrectionSearchResult.LineSyncedLyricsSearchResult ->
            plainLyrics.ifBlank { lineSyncedLyrics.toPlainLyrics() }
        is CorrectionSearchResult.SyllableSyncedLyricsSearchResult -> ""
    }

fun Song.toSongUi(): SongUi {
    return SongUi(
        id = id,
        title = title,
        artists = artists,
        album = album,
        sourceUrl = sourceUrl,
        artUrl = artUrl,
        lyrics =
            breakLyrics(
                lyrics.ifBlank {
                    syncedLyrics?.toPlainLyrics().orEmpty().ifBlank {
                        ttmlLyrics
                            ?.let(TTMLParser::parseTTML)
                            ?.joinToString("\n") { it.text }
                            .orEmpty()
                    }
                }
            ),
        geniusLyrics = geniusLyrics?.let { breakLyrics(it) },
    )
}

/** Romanized variants of every lyric source, derived from the loaded song and the preference. */
@Immutable
data class RomanizedLyrics(
    val plain: Map<Int, String> = emptyMap(),
    val genius: Map<Int, String> = emptyMap(),
) {
    val isEmpty: Boolean
        get() = plain.isEmpty() && genius.isEmpty()
}

fun SongUi.withRomanization(romanized: RomanizedLyrics): SongUi =
    if (romanized.isEmpty) {
        this
    } else {
        copy(romanizedLyrics = romanized.plain, romanizedGeniusLyrics = romanized.genius)
    }
