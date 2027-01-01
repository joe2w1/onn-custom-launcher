package com.joe2w1.onnlauncher.ui.theme

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Typography

private val Default = Typography()

/** TV Material defaults, with slightly heavier headings for legibility at 10 feet. */
val LauncherTypography = Default.copy(
    headlineSmall = Default.headlineSmall.copy(fontWeight = FontWeight.Medium),
    titleMedium = Default.titleMedium.copy(fontWeight = FontWeight.Medium, fontSize = 18.sp),
    labelLarge = Default.labelLarge.copy(fontSize = 15.sp),
)
