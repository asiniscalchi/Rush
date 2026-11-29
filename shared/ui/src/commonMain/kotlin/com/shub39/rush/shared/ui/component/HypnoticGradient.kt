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
package com.shub39.rush.shared.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.MeshGradientPainter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import com.shub39.rush.shared.ui.lerp
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/** Number of mesh patches along the vertical axis. */
private const val ROWS = 3

/** Number of mesh patches along the horizontal axis. */
private const val COLUMNS = 3

/**
 * How far a vertex may drift, as a fraction of the drawing bounds. Kept below half of the grid
 * spacing (`1 / COLUMNS / 2`) so neighbouring vertices can never cross and invert a patch.
 */
private const val WOBBLE = 0.12f

/** Phase of the fixed frame used by the share card. */
private const val STATIC_PHASE = 0.17f

/**
 * Resolution divisor for the mesh.
 *
 * `MeshGradientPainter` subdivides per patch by pixel size (roughly one vertex every 8px, capped at
 * 64 per axis per patch) and computes every vertex on the UI thread. A full screen 3x3 mesh is ~26k
 * vertices per frame, which drops a mid-range device to ~12fps. A soft gradient survives upscaling,
 * so the mesh is rendered into a smaller layer and scaled back up.
 */
private const val DOWNSCALE = 4

private const val TAU = 6.2831855f

/** Draws a fixed mesh gradient for the exported share card. */
@Composable
fun HypnoticGradient(modifier: Modifier = Modifier, colors: List<Color>) {
    if (colors.isEmpty()) return

    val painter =
        remember(colors) {
            MeshGradientPainter(rows = ROWS, columns = COLUMNS, hasBicubicColor = true) {
                for (row in 0..ROWS) {
                    for (column in 0..COLUMNS) {
                        val fx = column / COLUMNS.toFloat()
                        val fy = row / ROWS.toFloat()

                        val driftX = sin((STATIC_PHASE + fy * 1.5f + fx * 0.5f) * TAU) * WOBBLE
                        val driftY = sin((STATIC_PHASE + fx * 1.7f - fy * 0.4f) * TAU) * WOBBLE

                        setVertex(
                            row = row,
                            column = column,
                            // Vertices on an edge slide along it and corners stay pinned, so the
                            // mesh always covers the full bounds.
                            position =
                                Offset(
                                    x = if (column == 0 || column == COLUMNS) fx else fx + driftX,
                                    y = if (row == 0 || row == ROWS) fy else fy + driftY,
                                ),
                            color = colors.sampleColor(wave(fy * 0.55f + fx * 0.45f + STATIC_PHASE)),
                        )
                    }
                }
            }
        }

    BoxWithConstraints(modifier = modifier, contentAlignment = AbsoluteAlignment.TopLeft) {
        if (constraints.hasBoundedWidth && constraints.hasBoundedHeight) {
            Box(
                modifier =
                    Modifier.requiredSize(maxWidth / DOWNSCALE, maxHeight / DOWNSCALE)
                        .graphicsLayer {
                            scaleX = DOWNSCALE.toFloat()
                            scaleY = DOWNSCALE.toFloat()
                            transformOrigin = TransformOrigin(0f, 0f)
                        }
                        .paint(painter)
            )
        } else {
            Box(modifier = Modifier.paint(painter))
        }
    }
}

/** Maps [t] to a smooth color sampling weight between zero and one. */
private fun wave(t: Float): Float = (1f - cos(t * TAU)) / 2f

/** Samples this list of colours at [t] in `0f..1f`, interpolating between adjacent entries. */
private fun List<Color>.sampleColor(t: Float): Color {
    if (size == 1) return first()

    val scaled = t.coerceIn(0f, 1f) * (size - 1)
    val index = floor(scaled).toInt().coerceAtMost(size - 2)

    return lerp(this[index], this[index + 1], scaled - index)
}
