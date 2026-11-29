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
package com.shub39.rush.shared.ui.lyrics.component.customisation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.core.enums.LyricsBackground
import com.shub39.rush.shared.ui.lyrics.ApplyLyricsBackground
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.LyricsState
import com.shub39.rush.shared.ui.lyrics.component.PlainLyric
import com.shub39.rush.shared.ui.navigation.rushSharedBounds

@Composable
fun LyricsCustomisationPreview(
    state: LyricsPageState,
    cardBackground: Color,
    cardContent: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.rushSharedBounds("lyrics_card_container"),
        colors =
            CardDefaults.cardColors(containerColor = cardBackground, contentColor = cardContent),
        shape = RoundedCornerShape(16.dp),
    ) {
        Box {
            ApplyLyricsBackground(
                background = state.lyricsBackground,
                artUrl = (state.lyricsState as? LyricsState.Loaded)?.song?.artUrl,
                cardBackground = cardBackground,
            )

            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
                PlainLyric(
                    entry =
                        1 to
                            "This is a very very long text depicting how lyrics should appear based on these settings",
                    romanizedText = null,
                    textPrefs = state.textPrefs,
                    onClick = {},
                    containerColor =
                        if (state.lyricsBackground != LyricsBackground.SOLID_COLOR) {
                            Color.Transparent
                        } else cardBackground,
                    cardContent = cardContent,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
            }
        }
    }
}
