package com.example.catsmatch_3meowquest.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  SAFE AREA
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  The app draws edge to edge, which is what makes the backdrop reach the very
 *  top and bottom of the screen. The flip side is that anything the player has
 *  to touch must be kept clear of the system furniture, otherwise a phone with
 *  a three-button navigation bar (or a notch, or a curved-edge cutout) sits on
 *  top of the game's own buttons.
 *
 *  [safeInsets] is the union of the system bars and the display cutout, so the
 *  same modifier works for gesture navigation, three-button navigation, notches
 *  and hole-punch cameras — including in landscape, where the bar moves to the
 *  side. Backgrounds stay full-bleed; only interactive content is inset.
 */
val safeInsets: WindowInsets
    @Composable
    get() = WindowInsets.systemBars.union(WindowInsets.displayCutout)

/** Keeps content below the status bar / notch, and clear of curved side edges. */
@Composable
fun Modifier.safeTopPadding(): Modifier =
    windowInsetsPadding(safeInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))

/** Keeps content above the navigation bar (gesture pill or three buttons). */
@Composable
fun Modifier.safeBottomPadding(): Modifier =
    windowInsetsPadding(safeInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))

/** Full safe area — for screens whose content touches both ends. */
@Composable
fun Modifier.safeAreaPadding(): Modifier = windowInsetsPadding(safeInsets)
