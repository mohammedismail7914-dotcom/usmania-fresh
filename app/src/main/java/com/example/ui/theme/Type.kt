package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val PlusJakartaSans = FontFamily.SansSerif
val WorkSans = FontFamily.SansSerif

val HeadlineXlMobile = TextStyle(
  fontFamily = PlusJakartaSans,
  fontWeight = FontWeight.Bold,
  fontSize = 32.sp,
  lineHeight = 40.sp,
  letterSpacing = (-0.02).sp
)

val HeadlineLg = TextStyle(
  fontFamily = PlusJakartaSans,
  fontWeight = FontWeight.SemiBold,
  fontSize = 32.sp,
  lineHeight = 40.sp
)

val HeadlineMd = TextStyle(
  fontFamily = PlusJakartaSans,
  fontWeight = FontWeight.SemiBold,
  fontSize = 24.sp,
  lineHeight = 32.sp
)

val BodyLg = TextStyle(
  fontFamily = WorkSans,
  fontWeight = FontWeight.Normal,
  fontSize = 18.sp,
  lineHeight = 28.sp
)

val BodyMd = TextStyle(
  fontFamily = WorkSans,
  fontWeight = FontWeight.Normal,
  fontSize = 16.sp,
  lineHeight = 24.sp
)

val BodySm = TextStyle(
  fontFamily = WorkSans,
  fontWeight = FontWeight.Normal,
  fontSize = 14.sp,
  lineHeight = 20.sp
)

val LabelMd = TextStyle(
  fontFamily = WorkSans,
  fontWeight = FontWeight.SemiBold,
  fontSize = 14.sp,
  lineHeight = 16.sp,
  letterSpacing = 0.05.sp
)

val LabelSm = TextStyle(
  fontFamily = WorkSans,
  fontWeight = FontWeight.Medium,
  fontSize = 12.sp,
  lineHeight = 14.sp
)

// Set of Material typography styles to start with
val Typography = Typography(
  headlineLarge = HeadlineLg,
  headlineMedium = HeadlineMd,
  bodyLarge = BodyLg,
  bodyMedium = BodyMd,
  bodySmall = BodySm,
  labelMedium = LabelMd,
  labelSmall = LabelSm
)
