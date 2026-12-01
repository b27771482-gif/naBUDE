package com.nabude.app.core.designsystem

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val PrimaryPurple = Color(0xFF7B35D5)
val DeepPurple = Color(0xFF51218F)
val AccentOrange = Color(0xFFFF812E)
val LightOrange = Color(0xFFFFAA55)
val BackgroundDark = Color(0xFF100E16)
val SurfaceDark = Color(0xFF191622)
val SurfaceSecondaryDark = Color(0xFF211C2D)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFA7A0B4)
val DividerDark = Color(0xFF30283D)

object NbBrand {
    val horizontal: Brush = Brush.horizontalGradient(listOf(PrimaryPurple, AccentOrange))
    val diagonal: Brush = Brush.linearGradient(listOf(DeepPurple, PrimaryPurple, AccentOrange))
}
