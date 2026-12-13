package com.patunganku.app.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.*
import com.patunganku.app.utils.*
import com.patunganku.app.utils.formatRupiah

@Composable
fun HomeScreen(
    userName: String = "syahrini",
    onScanClick: () -> Unit = {},
    onCreateClick: () -> Unit = {},
    onSummaryClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomNavigation(onCreateClick = onCreateClick)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Halo, $userName! 👋",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Mau hitung patungan apa hari ini?",
                fontSize = 13.sp,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(24.dp))

            TotalCard(onSummaryClick = onSummaryClick)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Mulai patungan",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuCard(
                    icon = "▧",
                    title = "Scan struk",
                    subtitle = "Kamera atau galeri",
                    background = LightPink,
                    modifier = Modifier.weight(1f),
                    onClick = onScanClick
                )

                MenuCard(
                    icon = "✎",
                    title = "Input manual",
                    subtitle = "Tambah menu sendiri",
                    background = Color(0xFFFFFAFC),
                    modifier = Modifier.weight(1f),
                    onClick = onCreateClick
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Riwayat terbaru",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                Text(
                    text = "Lihat semua",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Maroon,
                    modifier = Modifier.clickable { }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            HistoryCard(
                initial = "S",
                title = "Makan di Tom Sushi",
                date = "Hari ini • 12.30",
                amount = formatRupiah(285000L)
            )

            Spacer(modifier = Modifier.height(10.dp))

            HistoryCard(
                initial = "K",
                title = "Kopi & dessert",
                date = "Kemarin • 19.15",
                amount = formatRupiah(96000L)
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
