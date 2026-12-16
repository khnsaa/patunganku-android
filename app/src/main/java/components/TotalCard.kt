package com.patunganku.app.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.domain.model.Bill
import com.patunganku.app.state.calculateGrandTotal
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.formatRupiah
import kotlin.math.roundToLong

private val DeepPurpleCard = Color(0xFF2D164E)
private val DeepPurpleBorder = Color(0xFF4A277C)
private val SoftLavenderText = Color(0xFFE5D4FF)

@Composable
fun TotalCard(
    bills: List<Bill>,
    onSummaryClick: () -> Unit
) {
    val totalAllBills = bills.sumOf { bill ->
        bill.calculateGrandTotal().roundToLong()
    }

    val unpaidBillCount = bills.count { bill ->
        bill.participants.any { !it.isPaid }
    }

    val hasBills = bills.isNotEmpty()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = hasBills) { onSummaryClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DeepPurpleCard),
        border = BorderStroke(1.dp, DeepPurpleBorder),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TOTAL TAGIHAN KESELURUHAN",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    color = SoftLavenderText
                )

                if (hasBills) {
                    Text(
                        text = "Lihat detail →",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = formatRupiah(totalAllBills),
                fontFamily = AnthropicSansFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = when {
                    !hasBills -> "Belum ada tagihan tercatat"
                    unpaidBillCount > 0 -> "Dari ${bills.size} patungan ($unpaidBillCount masih belum lunas)"
                    else -> "Dari ${bills.size} patungan (semua sudah lunas)"
                },
                fontFamily = AnthropicSansFamily,
                fontSize = 12.sp,
                color = SoftLavenderText.copy(alpha = 0.88f)
            )
        }
    }
}