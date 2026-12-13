package com.patunganku.app.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StatusLunas(
    isLunas: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isLunas) {
        Color(0xFFE5F5E9)
    } else {
        Color(0xFFFCE8E8)
    }

    val textColor = if (isLunas) {
        Color(0xFF248447)
    } else {
        Color(0xFFC03939)
    }

    Box(
        modifier = modifier
            .background(
                backgroundColor,
                RoundedCornerShape(50.dp)
            )
            .padding(
                horizontal = 12.dp,
                vertical = 6.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isLunas) "Lunas" else "Belum Lunas",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
