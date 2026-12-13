package com.patunganku.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.BackButton
import com.patunganku.app.components.SummaryMemberRow
import com.patunganku.app.utils.*
import com.patunganku.app.utils.formatRupiah

@Composable
fun SummaryScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit,
    paymentStatuses: Map<String, Boolean> = emptyMap(),
    onStatusToggle: (String) -> Unit = {}
) {
    val summaryMembers = listOf(
        "Devi" to formatRupiah(75000L),
        "Alya" to formatRupiah(68000L),
        "Nadia" to formatRupiah(72000L),
        "Rizky" to formatRupiah(70000L)
    )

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
                text = "Ringkasan",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Rincian patungan",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Makan di Sora • 11 Desember 2026",
            fontSize = 11.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(17.dp),
            colors = CardDefaults.cardColors(
                containerColor = Maroon
            )
        ) {
            Column(modifier = Modifier.padding(19.dp)) {
                Text(
                    text = "TOTAL TAGIHAN",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.85f)
                )

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = formatRupiah(285000L),
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "4 anggota • Bagi per menu",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Tagihan per orang",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Tekan status pembayaran untuk mengubahnya.",
            fontSize = 10.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(13.dp))

        summaryMembers.forEach { (name, amount) ->
            SummaryMemberRow(
                name = name,
                amount = amount,
                isLunas = paymentStatuses[name] ?: false,
                onStatusToggle = {
                    onStatusToggle(name)
                }
            )

            Spacer(modifier = Modifier.height(9.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFFAFC)
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                BorderPink
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 17.dp
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pajak & biaya layanan",
                    fontSize = 10.sp,
                    color = TextGray
                )

                Text(
                    text = "Termasuk",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(13.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Maroon,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Lanjut ke Status Pembayaran",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
