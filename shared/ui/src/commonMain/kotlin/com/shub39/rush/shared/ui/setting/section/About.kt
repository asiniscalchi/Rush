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
package com.shub39.rush.shared.ui.setting.section

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.shub39.rush.shared.ui.ContentMaxWidth
import com.shub39.rush.shared.ui.component.ExpressiveTopBar
import com.shub39.rush.shared.ui.component.LazierColumn
import com.shub39.rush.shared.ui.component.PageFill
import com.shub39.rush.shared.ui.detachedItemShape
import com.shub39.rush.shared.ui.endItemShape
import com.shub39.rush.shared.ui.leadingItemShape
import com.shub39.rush.shared.ui.listItemColors
import com.shub39.rush.shared.ui.setting.component.LicenseBottomSheet
import com.shub39.rush.shared.ui.theme.flexFontEmphasis
import com.shub39.rush.shared.ui.theme.flexFontRounded
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import rush.shared.ui.generated.resources.*

private const val FORK_SOURCE_URL = "https://github.com/asiniscalchi/Rush"
private const val UPSTREAM_URL = "https://github.com/shub39/Rush"

@Composable
fun About(versionName: String, onNavigateBack: () -> Unit, modifier: Modifier = Modifier) =
    PageFill(modifier = modifier) {
        val uriHandler = LocalUriHandler.current

        var showLicenseBottomSheet by remember { mutableStateOf(false) }

        if (showLicenseBottomSheet) {
            LicenseBottomSheet(onDismissRequest = { showLicenseBottomSheet = false })
        }

        Scaffold(
            modifier = Modifier.widthIn(max = ContentMaxWidth),
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                ExpressiveTopBar(
                    title = {
                        Text(
                            text = stringResource(Res.string.about),
                            fontFamily = flexFontEmphasis(),
                        )
                    },
                    navigationIcon = {
                        FilledTonalIconButton(onClick = onNavigateBack) {
                            Icon(
                                painter = painterResource(Res.drawable.arrow_back),
                                contentDescription = "Navigate Back",
                            )
                        }
                    },
                )
            },
        ) { padding ->
            LazierColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = padding,
            ) {
                item {
                    Card(shape = detachedItemShape()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier =
                                        Modifier.size(64.dp)
                                            .background(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = MaterialShapes.Cookie12Sided.toShape(),
                                            ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.app_icon),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(32.dp),
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Rush AS",
                                        style =
                                            MaterialTheme.typography.headlineMedium.copy(
                                                fontFamily = flexFontRounded()
                                            ),
                                    )
                                    if (versionName.isNotBlank()) {
                                        Text(
                                            text = versionName,
                                            style =
                                                MaterialTheme.typography.titleMedium.copy(
                                                    color = MaterialTheme.colorScheme.primary
                                                ),
                                        )
                                    }
                                }
                            }

                            Text(
                                text =
                                    "Rush AS is a fork of Rush by Shubham Gorai ($UPSTREAM_URL), " +
                                        "licensed under GPL-3.0. Source: $FORK_SOURCE_URL",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ListItem(
                            colors = listItemColors(),
                            leadingContent = {
                                Icon(
                                    painter = painterResource(Res.drawable.github),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                )
                            },
                            trailingContent = {
                                Icon(
                                    painter = painterResource(Res.drawable.open_link),
                                    contentDescription = null,
                                )
                            },
                            content = { Text(text = "Source Code") },
                            supportingContent = { Text(text = FORK_SOURCE_URL) },
                            modifier =
                                Modifier.clip(leadingItemShape()).clickable {
                                    uriHandler.openUri(FORK_SOURCE_URL)
                                },
                        )

                        ListItem(
                            colors = listItemColors(),
                            leadingContent = {
                                Icon(
                                    painter = painterResource(Res.drawable.github),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                )
                            },
                            trailingContent = {
                                Icon(
                                    painter = painterResource(Res.drawable.open_link),
                                    contentDescription = null,
                                )
                            },
                            content = { Text(text = "Upstream (Rush by Shubham Gorai)") },
                            supportingContent = { Text(text = UPSTREAM_URL) },
                            modifier =
                                Modifier.clip(endItemShape()).clickable {
                                    uriHandler.openUri(UPSTREAM_URL)
                                },
                        )
                    }
                }

                item {
                    ListItem(
                        colors = listItemColors(),
                        leadingContent = {
                            Icon(
                                painter = painterResource(Res.drawable.license),
                                contentDescription = null,
                            )
                        },
                        content = { Text(text = "License") },
                        supportingContent = { Text(text = "GPL-3.0 License") },
                        modifier =
                            Modifier.clip(detachedItemShape()).clickable {
                                showLicenseBottomSheet = true
                            },
                    )
                }
            }
        }
    }
