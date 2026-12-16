package screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.patunganku.app.domain.model.PersonSummary
import com.patunganku.app.state.calculateGrandTotal
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.*
import kotlin.math.roundToLong

@Composable
fun PaymentStatusScreen(
    bill: Bill? = null,
    summaries: List<PersonSummary> = emptyList(),
    onTogglePaid: (String) -> Unit = {},
    onSaveHistory: () -> Unit = {},
    onGoHome: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isSaved by remember(bill?.id) { mutableStateOf(false) }

    var paidIds by remember(bill?.id) {
        mutableStateOf(
            bill?.participants?.filter { it.isPaid }?.map { it.id }?.toSet() ?: emptySet()
        )
    }

    val participants = bill?.participants ?: summaries.map { it.participant }
    val amountByParticipantId = summaries.associate {
        it.participant.id to it.totalAmount.roundToLong()
    }
    val grandTotal = bill?.calculateGrandTotal()?.roundToLong()
        ?: summaries.sumOf { it.totalAmount }.roundToLong()
    val paidCount = participants.count { it.id in paidIds }
    val totalCount = participants.size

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
                    text = "Status Pembayaran",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                    color = TextDark
                )
            }

            Box(
                modifier = Modifier
                    .background(LightPink.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    .clickable { onGoHome() }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Home",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Maroon
                )
            }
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
            text = "${bill?.dateTime ?: "-"} • $totalCount anggota",
            fontFamily = AnthropicSansFamily,
            fontSize = 11.5.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = LightPink.copy(alpha = 0.7f)),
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

        Spacer(modifier = Modifier.height(18.dp))

        participants.forEach { participant ->
            val isPaid = participant.id in paidIds
            val nominal = amountByParticipantId[participant.id] ?: 0L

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
                            text = participant.name.firstOrNull()?.uppercase() ?: "?",
                            fontFamily = AnthropicSansFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Maroon
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = participant.name,
                            fontFamily = AnthropicSansFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )
                        Text(
                            text = formatRupiah(nominal),
                            fontFamily = AnthropicSansFamily,
                            fontSize = 11.5.sp,
                            color = TextGray
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isPaid) Color(0xFFE3F4E8) else LightPink.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(11.dp)
                            )
                            .clickable {
                                paidIds = if (isPaid) {
                                    paidIds - participant.id
                                } else {
                                    paidIds + participant.id
                                }
                                isSaved = false
                                onTogglePaid(participant.id)
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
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

        Spacer(modifier = Modifier.height(6.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF8FA)),
            border = BorderStroke(1.dp, BorderPink),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Status pembayaran",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 12.sp,
                    color = TextGray
                )
                Text(
                    text = "$paidCount dari $totalCount lunas",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = {
                onSaveHistory()
                isSaved = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSaved) Maroon.copy(alpha = 0.45f) else Maroon,
                contentColor = Color.White.copy(alpha = if (isSaved) 0.85f else 1f)
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
        ) {
            Text(
                text = if (isSaved) "Perubahan sudah disimpan!" else "Simpan Riwayat",
                fontFamily = AnthropicSansFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val message = buildStructuredWhatsAppReminder(
                    title = bill?.title ?: "Patungan Baru",
                    dateTime = bill?.dateTime ?: "-",
                    grandTotal = grandTotal,
                    participants = participants.map { p ->
                        Triple(
                            p.name,
                            amountByParticipantId[p.id] ?: 0L,
                            p.id in paidIds
                        )
                    }
                )
                shareWhatsAppStructured(context, message)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LightPink.copy(alpha = 0.75f),
                contentColor = Maroon
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
        ) {
            Text(
                text = "Kirim Pengingat WhatsApp",
                fontFamily = AnthropicSansFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

private fun buildStructuredWhatsAppReminder(
    title: String,
    dateTime: String,
    grandTotal: Long,
    participants: List<Triple<String, Long, Boolean>>
): String {
    val unpaidList = participants.filterNot { it.third }
    val paidList = participants.filter { it.third }

    return buildString {
        appendLine("*PATUNGANKU — RINCIAN PATUNGAN*")
        appendLine("Judul: $title")
        appendLine("Tanggal: $dateTime")
        appendLine("Total Tagihan: *${formatRupiah(grandTotal)}*")
        appendLine("------------------------------")

        appendLine("*Belum Lunas (${unpaidList.size}):*")
        if (unpaidList.isEmpty()) {
            appendLine("- Tidak ada")
        } else {
            unpaidList.forEachIndexed { idx, (name, nominal, _) ->
                appendLine("${idx + 1}. $name — *${formatRupiah(nominal)}*")
            }
        }

        appendLine()
        appendLine("*Sudah Lunas (${paidList.size}):*")
        if (paidList.isEmpty()) {
            appendLine("- Belum ada")
        } else {
            paidList.forEachIndexed { idx, (name, nominal, _) ->
                appendLine("${idx + 1}. $name — ${formatRupiah(nominal)}")
            }
        }
    }.trim()
}

private fun shareWhatsAppStructured(context: Context, text: String) {
    val waIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        setPackage("com.whatsapp")
        putExtra(Intent.EXTRA_TEXT, text)
    }

    try {
        context.startActivity(waIntent)
    } catch (_: ActivityNotFoundException) {
        val fallbackIntent = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            },
            "Kirim pengingat ke WhatsApp"
        )
        context.startActivity(fallbackIntent)
    }
}