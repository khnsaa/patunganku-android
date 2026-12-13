package com.patunganku.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.BackButton
import com.patunganku.app.components.ReceiptIllustration
import com.patunganku.app.components.SourceOption
import com.patunganku.app.utils.*

@Composable
fun ScanStrukScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BackButton(onClick = onBack)

            Text(
                text = "Scan Struk",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        }

        Spacer(modifier = Modifier.height(17.dp))

        Text(
            text = "Masukkan struk belanja",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Pilih sumber foto untuk mulai membaca menu.",
            fontSize = 13.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(28.dp))

        ReceiptIllustration()

        Spacer(modifier = Modifier.height(32.dp))

        SourceOption(
            icon = "▣",
            title = "Kamera",
            subtitle = "Ambil foto struk secara langsung",
            onClick = {}
        )

        Spacer(modifier = Modifier.height(14.dp))

        SourceOption(
            icon = "▨",
            title = "Galeri",
            subtitle = "Pilih foto dari perangkat",
            onClick = {}
        )

        Spacer(modifier = Modifier.height(42.dp))

        Text(
            text = "Foto akan diproses dengan teknologi OCR",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 12.sp,
            color = TextGray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
