package com.patunganku.app.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.BackButton
import com.patunganku.app.domain.model.Bill
import com.patunganku.app.domain.model.Participant
import com.patunganku.app.state.calculateGrandTotal
import com.patunganku.app.utils.*
import kotlin.math.roundToLong

@Composable
fun HistoryDetailScreen(
    bill: Bill,
    onBack: () -> Unit,
    onTogglePaid: (String) -> Unit,
    onDeleteBill: () -> Unit
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    val grandTotal = bill.calculateGrandTotal().roundToLong()

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = "Hapus Riwayat?", fontWeight = FontWeight.Bold) },
            text = { Text(text = "Riwayat patungan \"${bill.title}\" akan dihapus permanen dari perangkat.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteBill()
                    }
                ) {
                    Text(text = "Hapus", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = "Batal", color = TextGray)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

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
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            }

            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Hapus Riwayat",
                    tint = Color(0xFFD32F2F)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = bill.title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = bill.dateTime,
            fontSize = 12.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Kartu Total Patungan
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Maroon)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "TOTAL PATUNGAN",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatRupiah(grandTotal),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${bill.participants.size} anggota • ${if (bill.isEqualSplit) "Bagi rata" else "Bagi per menu"}",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Rincian Pesanan
        Text(
            text = "Rincian pesanan",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(0.8.dp, BorderPink)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                bill.items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.name,
                            fontSize = 12.sp,
                            color = TextDark,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatRupiah(item.price.roundToLong()),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )
                    }
                    if (index < bill.items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = BorderPink
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Pembayaran Anggota
        Text(
            text = "Pembayaran anggota (ketuk untuk ubah status)",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(0.8.dp, BorderPink)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                bill.participants.forEachIndexed { index, participant ->
                    val shareAmount = calculateParticipantShare(bill, participant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTogglePaid(participant.id) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = participant.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Text(
                                text = formatRupiah(shareAmount),
                                fontSize = 12.sp,
                                color = TextGray
                            )
                        }

                        val badgeBg = if (participant.isPaid) Color(0xFFE7F7EE) else Color(0xFFFFF1E6)
                        val badgeColor = if (participant.isPaid) Color(0xFF1F8B4D) else Color(0xFFC25E00)

                        Box(
                            modifier = Modifier
                                .background(badgeBg, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (participant.isPaid) "Lunas" else "Belum lunas",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                        }
                    }
                    if (index < bill.participants.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = BorderPink
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Info Offline-First
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LightPink, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                text = "Tersimpan di perangkat • Riwayat tetap tersedia setelah aplikasi ditutup.",
                fontSize = 11.sp,
                color = Maroon
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Tombol Bagikan Rincian
        Button(
            onClick = {
                val shareText = buildShareText(bill, grandTotal)
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(sendIntent, "Bagikan Rincian Patungan"))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Maroon,
                contentColor = Color.White
            )
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Bagikan Rincian",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun calculateParticipantShare(bill: Bill, participant: Participant): Long {
    if (bill.participants.isEmpty()) return 0L
    val subtotalPerson = if (bill.isEqualSplit) {
        bill.items.sumOf { it.price } / bill.participants.size
    } else {
        bill.items.sumOf { item ->
            if (item.assignedParticipantIds.contains(participant.id) && item.assignedParticipantIds.isNotEmpty()) {
                item.price / item.assignedParticipantIds.size
            } else {
                0.0
            }
        }
    }
    val extraMultiplier = 1.0 + ((bill.taxPercent + bill.serviceChargePercent) / 100.0)
    return (subtotalPerson * extraMultiplier).roundToLong()
}

private fun buildShareText(bill: Bill, grandTotal: Long): String {
    val sb = StringBuilder()
    sb.appendLine("*PatunganKu - ${bill.title}*")
    sb.appendLine("Tanggal: ${bill.dateTime}")
    sb.appendLine("Total Tagihan: ${formatRupiah(grandTotal)}")
    sb.appendLine()
    sb.appendLine("*Rincian per Anggota:*")
    bill.participants.forEach { p ->
        val share = formatRupiah(calculateParticipantShare(bill, p))
        val status = if (p.isPaid) "Lunas" else "Belum Lunas"
        sb.appendLine("- ${p.name}: $share ($status)")
    }
    return sb.toString().trim()
}