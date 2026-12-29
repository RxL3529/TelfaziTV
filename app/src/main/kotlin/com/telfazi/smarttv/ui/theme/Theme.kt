package com.telfazi.smarttv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

private val TelfaziDarkColorScheme = darkColorScheme(
  primary = TvCyan,
  onPrimary = TvBgDeep,
  primaryContainer = TvCyanSoft,
  onPrimaryContainer = TvTextPrimary,
  secondary = TvAmber,
  onSecondary = TvBgDeep,
  background = TvBgDeep,
  onBackground = TvTextPrimary,
  surface = TvBgSurface,
  onSurface = TvTextPrimary,
  surfaceVariant = TvBgCard,
  onSurfaceVariant = TvTextSecondary,
  outline = TvBorder,
  error = TvCrimson,
  onError = TvTextPrimary,
)

private val TelfaziTypography = Typography(
  headlineSmall = TextStyle(
    fontSize = 20.sp,
    fontWeight = FontWeight.Bold,
    color = TvTextPrimary,
  ),
  titleMedium = TextStyle(
    fontSize = 16.sp,
    fontWeight = FontWeight.SemiBold,
    color = TvTextPrimary,
  ),
  titleSmall = TextStyle(
    fontSize = 14.sp,
    fontWeight = FontWeight.SemiBold,
    color = TvTextPrimary,
  ),
  bodyMedium = TextStyle(
    fontSize = 14.sp,
    fontWeight = FontWeight.Normal,
    color = TvTextSecondary,
  ),
  bodySmall = TextStyle(
    fontSize = 12.sp,
    fontWeight = FontWeight.Normal,
    color = TvTextMuted,
  ),
  labelMedium = TextStyle(
    fontSize = 12.sp,
    fontWeight = FontWeight.Medium,
    color = TvTextPrimary,
  ),
  labelSmall = TextStyle(
    fontSize = 11.sp,
    fontWeight = FontWeight.Medium,
    color = TvTextSecondary,
  ),
)

@Composable
fun TelfaziTheme(content: @Composable () -> Unit) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(
      colorScheme = TelfaziDarkColorScheme,
      typography = TelfaziTypography,
      content = content,
    )
  }
}
