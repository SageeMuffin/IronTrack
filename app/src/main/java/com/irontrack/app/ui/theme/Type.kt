@file:OptIn(ExperimentalTextApi::class)

package com.irontrack.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.irontrack.app.R

/**
 * Manrope (police variable, licence OFL) : titres et chiffres. Le texte courant reste dans la police
 * du système pour garder la même densité de lecture qu'avant.
 */
val Manrope = FontFamily(
    Font(R.font.manrope, weight = FontWeight.Medium),
    Font(R.font.manrope, weight = FontWeight.SemiBold),
    Font(R.font.manrope, weight = FontWeight.Bold),
    Font(R.font.manrope, weight = FontWeight.ExtraBold),
)

/** Chiffres à chasse fixe : un chronomètre ne « danse » pas quand les secondes défilent. */
const val TabularNumbers = "tnum"

private val base = Typography()

private fun TextStyle.title(weight: FontWeight, tracking: Double = 0.0) =
    copy(fontFamily = Manrope, fontWeight = weight, letterSpacing = tracking.sp)

val IronTypography = Typography(
    displayLarge = base.displayLarge.title(FontWeight.ExtraBold, -1.0),
    displayMedium = base.displayMedium.title(FontWeight.ExtraBold, -0.8),
    displaySmall = base.displaySmall.title(FontWeight.ExtraBold, -0.6),
    headlineLarge = base.headlineLarge.title(FontWeight.ExtraBold, -0.5),
    headlineMedium = base.headlineMedium.title(FontWeight.Bold, -0.4),
    headlineSmall = base.headlineSmall.title(FontWeight.Bold, -0.3),
    titleLarge = base.titleLarge.title(FontWeight.Bold, -0.2),
    titleMedium = base.titleMedium.title(FontWeight.SemiBold),
    titleSmall = base.titleSmall.title(FontWeight.SemiBold),
    bodyLarge = base.bodyLarge.copy(letterSpacing = 0.15.sp),
    bodyMedium = base.bodyMedium.copy(letterSpacing = 0.1.sp),
    bodySmall = base.bodySmall.copy(letterSpacing = 0.1.sp, lineHeight = 17.sp),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
    labelMedium = base.labelMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp),
    labelSmall = base.labelSmall.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.3.sp),
)
