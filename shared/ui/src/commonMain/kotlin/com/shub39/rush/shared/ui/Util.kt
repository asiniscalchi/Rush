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
package com.shub39.rush.shared.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.unit.dp

expect fun blurAvailable(): Boolean

expect suspend fun Clipboard.copyToClipboard(text: String)

// fades the top of the composable to the bottom
fun Modifier.fadeTopToBottom(fadeHeightFraction: Float = 0.1f, bottom: Boolean = true): Modifier {
    require(fadeHeightFraction in 0f..1f) {
        "fadeHeightFraction must be between 0f and 1f, got $fadeHeightFraction"
    }

    return this.graphicsLayer { alpha = 0.99f }
        .drawWithCache {
            val fadeHeight = size.height * fadeHeightFraction
            val gradient =
                Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black),
                    tileMode = TileMode.Clamp,
                    startY = 0f,
                    endY = fadeHeight,
                )
            onDrawWithContent {
                drawContent()
                drawRect(brush = gradient, blendMode = BlendMode.DstIn)
            }
        }
        .blur(
            blurRadiusSpec =
                BlurRadiusSpec.verticalGradient(
                    if (!bottom) {
                        listOf(
                            BlurStop(0f, 6.dp),
                            BlurStop(fadeHeightFraction, 0.dp),
                            BlurStop(1f, 0.dp),
                        )
                    } else {
                        listOf(
                            BlurStop(0f, 6.dp),
                            BlurStop(fadeHeightFraction, 0.dp),
                            BlurStop(1 - fadeHeightFraction, 0.dp),
                            BlurStop(1f, 6.dp),
                        )
                    }
                ),
            edgeTreatment = BlurredEdgeTreatment.Unbounded,
        )
}

fun Modifier.conditional(condition: Boolean, modifier: Modifier.() -> Modifier): Modifier {
    return if (condition) {
        then(modifier(Modifier))
    } else {
        this
    }
}
