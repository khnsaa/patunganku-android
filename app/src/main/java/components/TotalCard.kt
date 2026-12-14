package com.patunganku.app.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.domain.model.Bill
import com.patunganku.app.state.calculateGrandTotal
import com.patunganku.app.utils.Maroon
import com.patunganku.app.utils.formatRupiah
import kotlin.math.roundToLong

@Composable
fun TotalCard(
    latestBill: Bill? = null,
    onSummaryClick: () -> Unit = {}
) {
    val totalNominal = latestBill?.calculateGrandTotal()?.roundToLong() ?: 0L
    val subtitleText = if (latestBill != null) {
        "${latestBill.title} •${latestBill.participants.size} anggota"
    } else {
        "Belum ada sesi patungan tersimpan"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Maroon
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "TOTAL PATUNGAN TERAKHIR",
                fontSize = 9.sp,
                color = Color.White.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = formatRupiah(totalNominal),
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = subtitleText,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.8f)
            )

            if (latestBill != null) {
                Spacer(modifier = Modifier.height(17.dp))

                Text(
                    text = "Lihat ringkasan",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.clickable {
                        onSummaryClick()
                    }
                )
            }
        }
    }
}