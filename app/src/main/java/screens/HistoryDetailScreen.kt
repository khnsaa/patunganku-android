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
import com.patunganku.app.domain.model.SplitCalculator
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.*
import kotlin.math.roundToLong

@Composable
fun HistoryDetailScreen(
    bill: Bill,
    onBack: () -> Unit,
    onTogglePaid: (String) -> Unit,
    onDeleteBill: () -> Unit
) {
    val summaries = SplitCalculator.calculateSummaries(
        participants = bill.participants,
        items = bill.items,
        isEqualSplit = bill.isEqualSplit,
        taxPercent = bill.taxPercent,
        serviceChargePercent = bill.serviceChargePercent
    )
    val amountMap = summaries.associate { it.participant.id to it.totalAmount.roundToLong() }

    val remainingTotal = summaries
        .filterNot { it.participant.isPaid }
        .sumOf { it.totalAmount }
        .roundToLong()

    val paidCount = bill.participants.count { it.isPaid }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BackButton(onClick = onBack)
                Text(
                    text = "Detail Riwayat",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                    color = TextDark
                )
            }

            Text(
                text = "Hapus",
                modifier = Modifier
                    .clickable { onDeleteBill() }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                fontFamily = AnthropicSansFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Maroon
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = bill.title,
            fontFamily = AnthropicSansFamily,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "${bill.dateTime} • ${bill.participants.size} anggota • $paidCount/${bill.participants.size} lunas",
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
                    text = if (remainingTotal > 0L) "SISA TAGIHAN" else "TOTAL TAGIHAN",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    color = TextGray
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatRupiah(remainingTotal),
                    fontFamily = AnthropicSansFamily,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    color = Maroon
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (remainingTotal > 0L) {
                        "Masih menunggu ${bill.participants.size - paidCount} anggota bayar"
                    } else {
                        "Semua anggota sudah lunas"
                    },
                    fontFamily = AnthropicSansFamily,
                    fontSize = 11.5.sp,
                    color = TextGray
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Status anggota",
            fontFamily = AnthropicSansFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(12.dp))

        bill.participants.forEach { member ->
            val share = amountMap[member.id] ?: 0L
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
                            text = member.name.firstOrNull()?.uppercase() ?: "?",
                            fontFamily = AnthropicSansFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Maroon
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = member.name,
                            fontFamily = AnthropicSansFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )
                        Text(
                            text = formatRupiah(share),
                            fontFamily = AnthropicSansFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Maroon
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (member.isPaid) Color(0xFFE3F4E8) else LightPink.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(11.dp)
                            )
                            .clickable { onTogglePaid(member.id) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (member.isPaid) "Lunas" else "Tandai",
                            fontFamily = AnthropicSansFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (member.isPaid) Color(0xFF1F7A3E) else Maroon
                        )
                    }
                }
            }
        }

        if (bill.items.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Daftar menu",
                fontFamily = AnthropicSansFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(10.dp))

            bill.items.forEach { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF8FA)),
                    border = BorderStroke(1.dp, BorderPink),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.name,
                            fontFamily = AnthropicSansFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextDark
                        )
                        Text(
                            text = formatRupiah(item.price.roundToLong()),
                            fontFamily = AnthropicSansFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Maroon
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}