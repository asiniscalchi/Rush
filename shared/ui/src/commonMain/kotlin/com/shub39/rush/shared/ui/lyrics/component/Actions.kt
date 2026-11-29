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
package com.shub39.rush.shared.ui.lyrics.component

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.buildAnnotatedString
import com.shub39.rush.shared.core.dataclasses.SongUi
import com.shub39.rush.shared.core.enums.Sources
import com.shub39.rush.shared.ui.copyToClipboard
import com.shub39.rush.shared.ui.lyrics.LyricsPageAction
import com.shub39.rush.shared.ui.sortMapByKeys
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import rush.shared.ui.generated.resources.*

data class ActionsState(
    val song: SongUi?,
    val selectedLines: Map<Int, String>,
    val source: Sources,
    val fitToScreen: Boolean,
) {
    /** Uses the fit-mode menu while there is no active line selection. */
    val canCompact: Boolean
        get() = fitToScreen && selectedLines.isEmpty()
}

@Composable
fun Actions(
    state: ActionsState,
    action: (LyricsPageAction) -> Unit,
    cardBackground: Color,
    cardContent: Color,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    isCustomisationsOpened: Boolean,
    allowCompact: Boolean = false,
) {
    val clipboardManager = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()

    val onCopy: () -> Unit = {
        if (state.song != null) {
            coroutineScope.launch {
                clipboardManager.copyToClipboard(
                    if (state.selectedLines.isEmpty()) {
                            buildAnnotatedString {
                                append(
                                    if (state.source == Sources.LRCLIB) {
                                        state.song.lyrics.joinToString("\n") { it.value }
                                    } else {
                                        state.song.geniusLyrics?.joinToString("\n") { it.value }
                                            ?: ""
                                    }
                                )
                            }
                        } else {
                            buildAnnotatedString {
                                append(
                                    state.selectedLines.sortMapByKeys().values.joinToString("\n")
                                )
                            }
                        }
                        .toString()
                )
            }
        }
    }

    val onSourceSwitch: () -> Unit = {
        action(
            LyricsPageAction.OnSourceChange(
                if (state.source == Sources.LRCLIB) Sources.GENIUS else Sources.LRCLIB
            )
        )
    }

    val onCorrectLyrics: () -> Unit = { action(LyricsPageAction.OnLyricsCorrect(true)) }

    val onFitToggle: (Boolean) -> Unit = { action(LyricsPageAction.OnFitToScreenToggle(it)) }

    val showSourceSwitch = state.selectedLines.isEmpty()
    val showCorrectLyrics = state.source == Sources.LRCLIB && state.selectedLines.isEmpty()
    val compact = allowCompact && state.canCompact

    if (compact) {
        FitToScreenButton(
            checked = state.fitToScreen,
            onCheckedChange = onFitToggle,
            cardBackground = cardBackground,
            cardContent = cardContent,
        )

        var menuExpanded by remember(state.song?.id) { mutableStateOf(false) }

        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    painter = painterResource(Res.drawable.more_vert),
                    contentDescription = stringResource(Res.string.more_options),
                )
            }

            val dismissMenu = { menuExpanded = false }

            DropdownMenu(expanded = menuExpanded, onDismissRequest = dismissMenu) {
                ActionMenuItem(
                    text = Res.string.customisations,
                    icon = Res.drawable.palette,
                    onDismiss = dismissMenu,
                    onClick = onEdit,
                    enabled = !isCustomisationsOpened,
                )

                ActionMenuItem(
                    text = Res.string.copy,
                    icon = Res.drawable.copy,
                    onDismiss = dismissMenu,
                    onClick = onCopy,
                )

                if (showSourceSwitch) {
                    val switchToLrcLib = state.source == Sources.GENIUS
                    ActionMenuItem(
                        text = if (switchToLrcLib) Res.string.lrclib else Res.string.genius,
                        icon = if (switchToLrcLib) Res.drawable.quote else Res.drawable.genius,
                        onDismiss = dismissMenu,
                        onClick = onSourceSwitch,
                    )
                }

                if (showCorrectLyrics) {
                    ActionMenuItem(
                        text = Res.string.correct_lyrics,
                        icon = Res.drawable.edit,
                        onDismiss = dismissMenu,
                        onClick = onCorrectLyrics,
                    )
                }
            }
        }

        return
    }

    IconButton(onClick = onEdit, enabled = !isCustomisationsOpened) {
        Icon(painter = painterResource(Res.drawable.palette), contentDescription = "Open Palette")
    }

    IconButton(onClick = onCopy) {
        Icon(painter = painterResource(Res.drawable.copy), contentDescription = "Copy")
    }

    if (showSourceSwitch) {
        IconButton(onClick = onSourceSwitch) {
            if (state.source == Sources.GENIUS) {
                Icon(painter = painterResource(Res.drawable.quote), contentDescription = "LrcLib")
            } else {
                Icon(painter = painterResource(Res.drawable.genius), contentDescription = "Genius")
            }
        }
    }

    if (showCorrectLyrics) {
        IconButton(onClick = onCorrectLyrics) {
            Icon(
                painter = painterResource(Res.drawable.edit),
                contentDescription = "Correct Lyrics",
            )
        }
    }

    if (state.selectedLines.isEmpty()) {
        FitToScreenButton(
            checked = state.fitToScreen,
            onCheckedChange = onFitToggle,
            cardBackground = cardBackground,
            cardContent = cardContent,
        )
    }

    if (state.selectedLines.isNotEmpty()) {
        IconButton(onClick = { onShare() }) {
            Icon(painter = painterResource(Res.drawable.share), contentDescription = "Share")
        }
    }

    if (state.selectedLines.isNotEmpty()) {
        IconButton(onClick = { action(LyricsPageAction.OnChangeSelectedLines(emptyMap())) }) {
            Icon(
                painter = painterResource(Res.drawable.close),
                contentDescription = stringResource(Res.string.clear_selection),
            )
        }
    }
}

@Composable
private fun ActionMenuItem(
    text: StringResource,
    icon: DrawableResource,
    onDismiss: () -> Unit,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    DropdownMenuItem(
        text = { Text(stringResource(text)) },
        onClick = {
            onDismiss()
            onClick()
        },
        enabled = enabled,
        leadingIcon = { Icon(painter = painterResource(icon), contentDescription = null) },
    )
}

@Composable
private fun FitToScreenButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    cardBackground: Color,
    cardContent: Color,
) {
    IconToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors =
            IconButtonDefaults.iconToggleButtonColors(
                checkedContentColor = cardBackground,
                checkedContainerColor = cardContent,
            ),
    ) {
        Icon(
            painter = painterResource(Res.drawable.fit_screen),
            contentDescription = stringResource(Res.string.fit_to_screen),
        )
    }
}
