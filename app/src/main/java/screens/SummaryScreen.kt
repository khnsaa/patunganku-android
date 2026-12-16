package com.patunganku.app.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.BackButton
import com.patunganku.app.domain.model.Bill
import com.patunganku.app.domain.model.PersonSummary
import com.patunganku.app.state.calculateGrandTotal
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.*
import kotlin.math.roundToLong

@Composable
fun SummaryScreen(
    bill: Bill? = null,
    summaries: List<PersonSummary> = emptyList(),
    paymentStatuses: Map<String, Boolean> = emptyMap(),
    onStatusToggle: (String) -> Unit = {},
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val grandTotal = bill?.calculateGrandTotal()?.roundToLong()
        ?: summaries.sumOf { it.totalAmount }.roundToLong()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BackButton(onClick = onBack)
            Text(
                text = "Ringkasan",
                fontFamily = AnthropicSansFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = TextDark
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = bill?.title ?: "Patungan Baru",
            fontFamily = AnthropicSansFamily,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "${bill?.dateTime ?: "-"} • ${summaries.size} anggota",
            fontFamily = AnthropicSansFamily,
            fontSize = 11.5.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = LightPink.copy(alpha = 0.72f)),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "TOTAL TAGIHAN",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    color = TextGray
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatRupiah(grandTotal),
                    fontFamily = AnthropicSansFamily,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    color = Maroon
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Rincian per orang",
            fontFamily = AnthropicSansFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(12.dp))

        summaries.forEach { summary ->
            val participantId = summary.participant.id
            val isPaid = paymentStatuses[participantId] ?: summary.participant.isPaid

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderPink),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(LightPink.copy(alpha = 0.85f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = summary.participant.name.firstOrNull()?.uppercase() ?: "?",
                            fontFamily = AnthropicSansFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Maroon
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = summary.participant.name,
                            fontFamily = AnthropicSansFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )
                        Text(
                            text = formatRupiah(summary.totalAmount.roundToLong()),
                            fontFamily = AnthropicSansFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Maroon
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isPaid) Color(0xFFE3F4E8) else LightPink.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(11.dp)
                            )
                            .clickable { onStatusToggle(participantId) }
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
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Maroon,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
        ) {
            Text(
                text = "Lanjut ke Status Pembayaran",
                fontFamily = AnthropicSansFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}