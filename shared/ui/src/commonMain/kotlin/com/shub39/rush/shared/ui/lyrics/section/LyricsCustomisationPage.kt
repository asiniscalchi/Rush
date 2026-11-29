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

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.ui.LocalInSplitPane
import com.shub39.rush.shared.ui.LocalWindowSizeClass
import com.shub39.rush.shared.ui.WindowSize.Companion.isHeightCompact
import com.shub39.rush.shared.ui.WindowSize.Companion.isWidthCompact
import com.shub39.rush.shared.ui.WindowSize.Companion.isWidthExpanded
import com.shub39.rush.shared.ui.WindowSize.Companion.isWidthMedium
import com.shub39.rush.shared.ui.component.ColorPickerDialog
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.lyrics.LyricsPageState
import com.shub39.rush.shared.ui.lyrics.component.customisation.LyricsCustomisationPreview
import com.shub39.rush.shared.ui.lyrics.component.customisation.lyricsCustomisationSettings
import com.shub39.rush.shared.ui.lyrics.getCardColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import rush.shared.ui.generated.resources.*

@Composable
fun LyricsCustomisationsPage(
    modifier: Modifier = Modifier,
    isProUser: Boolean,
    onOpenPaywall: (source: String) -> Unit,
    onProFeatureShown: (feature: String) -> Unit,
    onNavigateBack: () -> Unit,
    state: LyricsPageState,
    onAction: (LyricsPageAction) -> Unit,
) =
    Box(modifier = modifier.background(MaterialTheme.colorScheme.surface)) {
        val (cardBackground, cardContent) = getCardColors(state)

        var colorPickerDialog by remember { mutableStateOf(false) }

        var editTarget by remember { mutableStateOf("content") }

        val windowSizeClass = LocalWindowSizeClass.current

        if (colorPickerDialog) {
            ColorPickerDialog(
                initialColor =
                    if (editTarget == "content") {
                        Color(state.mCardContent)
                    } else Color(state.mCardBackground),
                onSelect = {
                    if (editTarget == "content") {
                        onAction(LyricsPageAction.OnUpdatemContent(it.toArgb()))
                    } else {
                        onAction(LyricsPageAction.OnUpdatemBackground(it.toArgb()))
                    }
                },
                onDismiss = { colorPickerDialog = false },
            )
        }

        // In a split scene the lyrics are already visible in the sibling pane, so the preview is
        // only
        // rendered when this page has the whole window.
        val showPreview = !LocalInSplitPane.current

        // Side by side on desktop-class windows and on mobile landscape (a short medium window).
        val showPreviewOnSide =
            showPreview &&
                (windowSizeClass.isWidthExpanded() ||
                    (windowSizeClass.isWidthMedium() && windowSizeClass.isHeightCompact()))

        when {
            showPreviewOnSide -> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(stringResource(Res.string.customisations)) },
                            colors =
                                TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                            navigationIcon = {
                                FilledTonalIconButton(onClick = onNavigateBack) {
                                    Icon(
                                        painter = painterResource(Res.drawable.arrow_back),
                                        contentDescription = "Navigate Back",
                                    )
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { onAction(LyricsPageAction.OnCustomisationReset) }
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.refresh),
                                        contentDescription = "Reset Defaults",
                                    )
                                }
                            },
                        )
                    }
                ) { paddingValues ->
                    Row(
                        modifier =
                            Modifier.padding(
                                    start =
                                        paddingValues.calculateLeftPadding(
                                            LocalLayoutDirection.current
                                        ),
                                    end =
                                        paddingValues.calculateRightPadding(
                                            LocalLayoutDirection.current
                                        ),
                                )
                                .fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(
                            modifier =
                                Modifier.weight(1f)
                                    .verticalScroll(rememberScrollState())
                                    .padding(
                                        top = paddingValues.calculateTopPadding() + 16.dp,
                                        start = 16.dp,
                                        bottom = 16.dp,
                                    ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            LyricsCustomisationPreview(
                                state = state,
                                cardBackground = cardBackground,
                                cardContent = cardContent,
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            contentPadding =
                                PaddingValues(
                                    top = paddingValues.calculateTopPadding() + 16.dp,
                                    end = 16.dp,
                                    bottom = paddingValues.calculateBottomPadding() + 60.dp,
                                ),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            lyricsCustomisationSettings(
                                isProUser = isProUser,
                                onOpenPaywall = onOpenPaywall,
                                onProFeatureShown = onProFeatureShown,
                                state = state,
                                onAction = onAction,
                                onShowColorPickerDialog = {
                                    editTarget = it
                                    colorPickerDialog = true
                                },
                            )
                        }
                    }
                }
            }

            else -> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = stringResource(Res.string.customisations),
                                    maxLines = 1,
                                    modifier = Modifier.basicMarquee(),
                                )
                            },
                            colors =
                                TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                ),
                            navigationIcon = {
                                FilledTonalIconButton(onClick = onNavigateBack) {
                                    Icon(
                                        painter = painterResource(Res.drawable.arrow_back),
                                        contentDescription = "Navigate Back",
                                    )
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { onAction(LyricsPageAction.OnCustomisationReset) }
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.refresh),
                                        contentDescription = "Reset Defaults",
                                    )
                                }
                            },
                        )
                    }
                ) { paddingValues ->
                    LazyColumn(
                        modifier =
                            Modifier.padding(top = paddingValues.calculateTopPadding())
                                .fillMaxSize()
                                .animateContentSize(),
                        contentPadding =
                            PaddingValues(bottom = paddingValues.calculateBottomPadding() + 60.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Compact width pins the preview to the top, medium width with a tall
                        // window
                        // shows it as a regular item.
                        when {
                            !showPreview -> item { Spacer(modifier = Modifier.height(8.dp)) }

                            windowSizeClass.isWidthCompact() ->
                                stickyHeader {
                                    PreviewHeader(
                                        state = state,
                                        cardBackground = cardBackground,
                                        cardContent = cardContent,
                                        modifier =
                                            Modifier.background(
                                                color =
                                                    MaterialTheme.colorScheme.surfaceContainerLow,
                                                shape =
                                                    RoundedCornerShape(
                                                        bottomStart = 32.dp,
                                                        bottomEnd = 32.dp,
                                                    ),
                                            ),
                                    )
                                }

                            else ->
                                item {
                                    PreviewHeader(
                                        state = state,
                                        cardBackground = cardBackground,
                                        cardContent = cardContent,
                                        modifier = Modifier.padding(top = 8.dp),
                                    )
                                }
                        }

                        lyricsCustomisationSettings(
                            isProUser = isProUser,
                            onOpenPaywall = onOpenPaywall,
                            onProFeatureShown = onProFeatureShown,
                            state = state,
                            onAction = onAction,
                            onShowColorPickerDialog = {
                                editTarget = it
                                colorPickerDialog = true
                            },
                        )
                    }
                }
            }
        }
    }

/**
 * The lyrics preview, shared by the compact (sticky) and medium (regular item) single column
 * layouts.
 */
@Composable
private fun PreviewHeader(
    state: LyricsPageState,
    cardBackground: Color,
    cardContent: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        LyricsCustomisationPreview(
            state = state,
            cardBackground = cardBackground,
            cardContent = cardContent,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        )
    }
}
