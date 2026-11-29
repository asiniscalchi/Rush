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
package com.shub39.rush.shared.ui.lyrics.section

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.core.dataclasses.ExtractedColors
import com.shub39.rush.shared.core.dataclasses.LyricsPrefs
import com.shub39.rush.shared.core.dataclasses.SongUi
import com.shub39.rush.shared.core.enums.CardColors
import com.shub39.rush.shared.core.enums.LyricsAlignment
import com.shub39.rush.shared.core.enums.LyricsBackground
import com.shub39.rush.shared.ui.LocalWindowSizeClass
import com.shub39.rush.shared.ui.LyricsMaxWidth
import com.shub39.rush.shared.ui.RushPreviewWrapper
import com.shub39.rush.shared.ui.WindowSize.Companion.isLyricsPortrait
import com.shub39.rush.shared.ui.component.ArtFromUrl
import com.shub39.rush.shared.ui.component.Empty
import com.shub39.rush.shared.ui.component.PageFill
import com.shub39.rush.shared.ui.conditional
import com.shub39.rush.shared.ui.fadeTopToBottom
import com.shub39.rush.shared.ui.lyrics.ApplyLyricsBackground
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.LyricsState
import com.shub39.rush.shared.ui.lyrics.component.Actions
import com.shub39.rush.shared.ui.lyrics.component.ActionsState
import com.shub39.rush.shared.ui.lyrics.component.ErrorCard
import com.shub39.rush.shared.ui.lyrics.component.FetchingCard
import com.shub39.rush.shared.ui.lyrics.component.LrcCorrectDialog
import com.shub39.rush.shared.ui.lyrics.component.PlainLyrics
import com.shub39.rush.shared.ui.lyrics.getCardColors
import com.shub39.rush.shared.ui.navigation.getImageBoundsTransform
import com.shub39.rush.shared.ui.navigation.getTextBoundsTransform
import com.shub39.rush.shared.ui.navigation.rushSharedBounds
import com.shub39.rush.shared.ui.session.SessionState
import com.shub39.rush.shared.ui.theme.flexFontRounded
import com.shub39.rush.shared.ui.toAlignment
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import rush.shared.ui.generated.resources.*

@Composable
fun LyricsPage(
    modifier: Modifier = Modifier,
    onNavigateToCustomisations: () -> Unit,
    onShare: () -> Unit,
    action: (LyricsPageAction) -> Unit,
    state: LyricsPageState,
    isCustomisationsOpened: Boolean,
    onOpenSearchSheet: () -> Unit,
) =
    PageFill(modifier = modifier) {
        val lazyListState = rememberLazyListState()
        val windowSizeClass = LocalWindowSizeClass.current

        val (cardBackground, cardContent) = getCardColors(state)

        var controlsVisible by remember { mutableStateOf(true) }
        var interactionCount by remember { mutableIntStateOf(0) }

        val top by remember { derivedStateOf { lazyListState.firstVisibleItemIndex } }

        val songId = (state.lyricsState as? LyricsState.Loaded)?.song?.id
        val loadedSong = (state.lyricsState as? LyricsState.Loaded)?.song
        val lyricsAlignment =
            remember(state.textPrefs.lyricsAlignment) {
                state.textPrefs.lyricsAlignment.toAlignment()
            }
        val actionsState =
            remember(loadedSong, state.selectedLines, state.source, state.fitToScreen) {
                ActionsState(
                    song = loadedSong,
                    selectedLines = state.selectedLines,
                    source = state.source,
                    fitToScreen = state.fitToScreen,
                )
            }

        LaunchedEffect(songId) {
            if (songId == null) return@LaunchedEffect
            delay(100.milliseconds)
            lazyListState.animateScrollToItem(0)
        }

        LaunchedEffect(controlsVisible, state.hideUI, interactionCount) {
            if (controlsVisible && state.hideUI) {
                delay(5000.milliseconds)
                controlsVisible = false
            }
        }

        // Content Start
        Box(
            modifier =
                Modifier.fillMaxSize().keepScreenOn().pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(pass = PointerEventPass.Initial)
                            controlsVisible = true
                            interactionCount++
                        }
                    }
                }
        ) {
            Card(
                modifier = Modifier.fillMaxSize().rushSharedBounds("lyrics_card_container"),
                colors =
                    CardDefaults.cardColors(
                        containerColor = cardBackground,
                        contentColor = cardContent,
                    ),
                shape = RoundedCornerShape(0.dp),
            ) {
                AnimatedContent(
                    targetState = state.lyricsState,
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) { lyricsState ->
                    when (lyricsState) {
                        LyricsState.Idle -> {
                            Empty(
                                suggestion = false,
                                color = cardContent,
                                icon = Res.drawable.music,
                            )
                        }

                        is LyricsState.Fetching -> {
                            FetchingCard(
                                fetching = lyricsState.name,
                                colors = Pair(cardContent, cardBackground),
                            )
                        }

                        is LyricsState.LyricsError -> {
                            ErrorCard(
                                error = lyricsState.errorCode,
                                debugMessage = lyricsState.debugMessage,
                                colors = Pair(cardContent, cardBackground),
                            )
                        }

                        is LyricsState.Loaded -> {
                            // Updating colors
                            LaunchedEffect(lyricsState.song.artUrl) {
                                lyricsState.song.artUrl?.let {
                                    action(LyricsPageAction.UpdateExtractedColors(it))
                                }
                            }

                            PageFill {
                                ApplyLyricsBackground(
                                    background = state.lyricsBackground,
                                    artUrl = lyricsState.song.artUrl,
                                    cardBackground = cardBackground,
                                )

                                Column(modifier = Modifier.widthIn(max = LyricsMaxWidth)) {
                                    if (windowSizeClass.isLyricsPortrait()) {
                                        // portrait ui
                                        Box(
                                            modifier = Modifier.fillMaxWidth(),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(
                                                modifier =
                                                    Modifier.fillMaxWidth()
                                                        .padding(
                                                            start = 16.dp,
                                                            end = 16.dp,
                                                            top = 36.dp,
                                                        ),
                                                horizontalAlignment = lyricsAlignment,
                                            ) {
                                                Spacer(modifier = Modifier.height(20.dp))

                                                // Not animated while fitting, every frame of the
                                                // animation would change the space for the lyrics.
                                                // Hiding it regardless of the scroll position also
                                                // stops scrolling from changing that space.
                                                if (!state.fitToScreen) {
                                                    AnimatedVisibility(visible = top <= 2) {
                                                        ArtFromUrl(
                                                            imageUrl = lyricsState.song.artUrl!!,
                                                            highlightColor = cardContent,
                                                            baseColor = Color.Transparent,
                                                            contentScale = ContentScale.Crop,
                                                            modifier =
                                                                Modifier.rushSharedBounds(
                                                                        "song_art_${lyricsState.song.title}_${lyricsState.song.artists}",
                                                                        getImageBoundsTransform(),
                                                                    )
                                                                    .size(80.dp)
                                                                    .aspectRatio(1f)
                                                                    .clip(
                                                                        MaterialTheme.shapes.small
                                                                    ),
                                                        )
                                                    }
                                                }

                                                val titleAndArtist: @Composable () -> Unit = {
                                                    Text(
                                                        text = lyricsState.song.title,
                                                        style =
                                                            MaterialTheme.typography.headlineMedium
                                                                .copy(
                                                                    fontFamily = flexFontRounded()
                                                                ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier =
                                                            Modifier.rushSharedBounds(
                                                                    "song_title_${lyricsState.song.title}_${lyricsState.song.artists}",
                                                                    boundsTransform =
                                                                        getTextBoundsTransform(),
                                                                )
                                                                .padding(top = 8.dp)
                                                                .basicMarquee(),
                                                    )

                                                    Text(
                                                        text = lyricsState.song.artists,
                                                        style =
                                                            MaterialTheme.typography.titleMedium,
                                                        fontFamily = flexFontRounded(),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier =
                                                            Modifier.rushSharedBounds(
                                                                    "song_artist_${lyricsState.song.title}_${lyricsState.song.artists}",
                                                                    boundsTransform =
                                                                        getTextBoundsTransform(),
                                                                )
                                                                .basicMarquee(),
                                                    )
                                                }
                                                val portraitActions: @Composable () -> Unit = {
                                                    Actions(
                                                        state = actionsState,
                                                        action = action,
                                                        cardBackground = cardBackground,
                                                        cardContent = cardContent,
                                                        onShare = onShare,
                                                        onEdit = onNavigateToCustomisations,
                                                        isCustomisationsOpened =
                                                            isCustomisationsOpened,
                                                        allowCompact = true,
                                                    )
                                                }

                                                if (actionsState.canCompact) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment =
                                                            Alignment.CenterVertically,
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.weight(1f),
                                                            horizontalAlignment = lyricsAlignment,
                                                        ) {
                                                            titleAndArtist()
                                                        }

                                                        Row { portraitActions() }
                                                    }
                                                } else {
                                                    titleAndArtist()

                                                    // Actions Row
                                                    AnimatedVisibility(visible = controlsVisible) {
                                                        Row(
                                                            modifier =
                                                                Modifier.padding(vertical = 8.dp)
                                                                    .animateContentSize()
                                                                    .horizontalScroll(
                                                                        rememberScrollState()
                                                                    )
                                                        ) {
                                                            portraitActions()
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        PlainLyrics(
                                            state = state,
                                            lazyListState = lazyListState,
                                            cardContent = cardContent,
                                            action = action,
                                            modifier =
                                                Modifier.weight(1f).conditional(
                                                    !state.fitToScreen
                                                ) {
                                                    fadeTopToBottom()
                                                },
                                            onOpenSearchSheet = onOpenSearchSheet,
                                            fitInsets =
                                                WindowInsets.safeDrawing.only(
                                                    WindowInsetsSides.Bottom
                                                ),
                                        )
                                    } else {
                                        // landscape UI
                                        Row(
                                            modifier =
                                                Modifier.fillMaxSize()
                                                    .padding(start = 36.dp, end = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        ) {
                                            val visible by
                                                animateFloatAsState(
                                                    targetValue = if (controlsVisible) 1f else 0f
                                                )
                                            Column(
                                                modifier =
                                                    Modifier.animateContentSize()
                                                        .verticalScroll(rememberScrollState())
                                                        .alpha(visible)
                                            ) {
                                                Actions(
                                                    state = actionsState,
                                                    action = action,
                                                    cardBackground = cardBackground,
                                                    cardContent = cardContent,
                                                    onShare = onShare,
                                                    onEdit = onNavigateToCustomisations,
                                                    isCustomisationsOpened = isCustomisationsOpened,
                                                )
                                            }

                                            Column(
                                                modifier =
                                                    Modifier.fillMaxWidth(0.3f)
                                                        .animateContentSize(),
                                                horizontalAlignment = Alignment.Start,
                                            ) {
                                                ArtFromUrl(
                                                    imageUrl = lyricsState.song.artUrl!!,
                                                    highlightColor = cardContent,
                                                    baseColor = Color.Transparent,
                                                    contentScale = ContentScale.Fit,
                                                    modifier =
                                                        Modifier.rushSharedBounds(
                                                                "song_art_${lyricsState.song.title}_${lyricsState.song.artists}",
                                                                getImageBoundsTransform(),
                                                            )
                                                            .fillMaxWidth(0.8f)
                                                            .aspectRatio(1f)
                                                            .clip(MaterialTheme.shapes.large),
                                                )

                                                Spacer(modifier = Modifier.height(12.dp))

                                                Text(
                                                    text = lyricsState.song.title,
                                                    style =
                                                        MaterialTheme.typography.titleLarge.copy(
                                                            fontFamily = flexFontRounded()
                                                        ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier =
                                                        Modifier.rushSharedBounds(
                                                                "song_title_${lyricsState.song.title}_${lyricsState.song.artists}",
                                                                getTextBoundsTransform(),
                                                            )
                                                            .basicMarquee(),
                                                )

                                                Text(
                                                    text = lyricsState.song.artists,
                                                    style =
                                                        MaterialTheme.typography.bodyMedium.copy(
                                                            fontFamily = flexFontRounded()
                                                        ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier =
                                                        Modifier.rushSharedBounds(
                                                                "song_artist_${lyricsState.song.title}_${lyricsState.song.artists}",
                                                                getTextBoundsTransform(),
                                                            )
                                                            .basicMarquee(),
                                                )
                                            }

                                            PlainLyrics(
                                                state = state,
                                                lazyListState = lazyListState,
                                                cardContent = cardContent,
                                                action = action,
                                                onOpenSearchSheet = onOpenSearchSheet,
                                                modifier =
                                                    Modifier.weight(1f).fillMaxHeight().conditional(
                                                        !state.fitToScreen
                                                    ) {
                                                        fadeTopToBottom()
                                                    },
                                                fitInsets =
                                                    WindowInsets.safeDrawing.only(
                                                        WindowInsetsSides.Vertical +
                                                            WindowInsetsSides.End
                                                    ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Lyrics Correction from LRCLIB
        if (state.lyricsCorrect) {
            LrcCorrectDialog(
                action = action,
                state = state,
                track = (state.lyricsState as? LyricsState.Loaded)?.song?.title ?: "",
                artist = (state.lyricsState as? LyricsState.Loaded)?.song?.artists ?: "",
            )
        }
    }

@PreviewWrapper(RushPreviewWrapper::class)
@PreviewScreenSizes
@Preview(
    device = "spec:width=411dp,height=891dp",
    showSystemUi = false,
    showBackground = false,
    fontScale = 1.0f,
)
@Composable
private fun LyricsPagePreview() {
    LyricsPage(
        onNavigateToCustomisations = {},
        onShare = {},
        action = {},
        state =
            LyricsPageState(
                session =
                    SessionState(
                        song =
                            SongUi(
                                id = 0L,
                                title = "Sample Title",
                                artists = "Sample Artist",
                                album = "Sample Album",
                                sourceUrl = "",
                                artUrl = "",
                                lyrics =
                                    (0..100).associateWith { "Line No : $it" }.entries.toList(),
                                geniusLyrics = null,
                            ),
                        extractedColors =
                            ExtractedColors(
                                cardContentMuted = Color.White.toArgb(),
                                cardContentDominant = Color.White.toArgb(),
                                cardBackgroundMuted = Color.Cyan.toArgb(),
                                cardBackgroundDominant = Color.Blue.toArgb(),
                            ),
                    ),
                prefs =
                    LyricsPrefs(
                        cardColors = CardColors.VIBRANT,
                        alignment = LyricsAlignment.START,
                        lyricsBackground = LyricsBackground.SOLID_COLOR,
                    ),
                lyricsState =
                    LyricsState.Loaded(
                        SongUi(
                            id = 0L,
                            title = "Sample Title",
                            artists = "Sample Artist",
                            album = "Sample Album",
                            sourceUrl = "",
                            artUrl = "",
                            lyrics = (0..100).associateWith { "Line No : $it" }.entries.toList(),
                            geniusLyrics = null,
                        )
                    ),
            ),
        isCustomisationsOpened = false,
        onOpenSearchSheet = {},
    )
}
