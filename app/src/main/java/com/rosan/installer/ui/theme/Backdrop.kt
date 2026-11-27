// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape

/**
 * Placeholder backdrop type retained for Material 3 screen signatures after Miuix blur removal.
 */
class LayerBackdrop

fun Modifier.layerBackdrop(backdrop: LayerBackdrop): Modifier = this

@Composable
fun rememberMaterial3BlurBackdrop(enableBlur: Boolean): LayerBackdrop? = null

@Composable
fun LayerBackdrop?.getMaterial3AppBarColor(): Color = MaterialTheme.colorScheme.surfaceContainer

@Composable
fun Modifier.installerMaterial3BlurEffect(
    backdrop: LayerBackdrop?,
    enabled: Boolean = true,
    blurRadius: Float = 25f,
    shape: Shape = RectangleShape,
): Modifier = this
