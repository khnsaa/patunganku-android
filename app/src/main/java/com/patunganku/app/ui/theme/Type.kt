package com.patunganku.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.patunganku.app.R

val PlusJakartaSans = FontFamily(
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Normal
    ),
    Font(
        resId = R.font.plus_jakarta_sans,
        weight = FontWeight.Bold
    )
)

val AnthropicSansFamily = FontFamily(
    Font(R.font.anthropic_sans_web_light, FontWeight.Light),
    Font(R.font.anthropic_sans_web_regular, FontWeight.Normal),
    Font(R.font.anthropic_sans_web_medium, FontWeight.Medium),
    Font(R.font.anthropic_sans_web_semibold, FontWeight.SemiBold),
    Font(R.font.anthropic_sans_web_bold, FontWeight.Bold),
    Font(R.font.anthropic_sans_web_extrabold, FontWeight.ExtraBold)
)

val PatunganKuTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = AnthropicSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontFamily = AnthropicSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontFamily = AnthropicSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.15).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AnthropicSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontFamily = AnthropicSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.05.sp
    ),
    labelLarge = TextStyle(
        fontFamily = AnthropicSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = AnthropicSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
)

val Typography = PatunganKuTypography