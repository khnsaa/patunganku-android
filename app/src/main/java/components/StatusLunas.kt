package com.patunganku.app.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.LightPink
import com.patunganku.app.utils.Maroon

@Composable
fun StatusLunasChip(
    isPaid: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = if (isPaid) Color(0xFFE3F4E8) else LightPink.copy(alpha = 0.75f),
                shape = RoundedCornerShape(11.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isPaid) "Lunas" else "Tandai",
            fontFamily = AnthropicSansFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isPaid) Color(0xFF1F7A3E) else Maroon
        )
    }
}