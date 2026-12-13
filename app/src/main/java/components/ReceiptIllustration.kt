package com.patunganku.app.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.utils.LightPink
import com.patunganku.app.utils.Maroon
import com.patunganku.app.utils.TextGray

@Composable
fun ReceiptIllustration() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .background(
                LightPink,
                RoundedCornerShape(22.dp)
            )
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .width(154.dp)
                .height(194.dp)
                .background(
                    Color.White,
                    RoundedCornerShape(16.dp)
                )
                .padding(
                    horizontal = 20.dp,
                    vertical = 20.dp
                )
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth(
                            when (index) {
                                0 -> 1f
                                1 -> 0.78f
                                else -> 0.88f
                            }
                        )
                        .height(7.dp)
                        .background(
                            Color(0xFFECE6EA),
                            CircleShape
                        )
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            Spacer(modifier = Modifier.height(5.dp))

            HorizontalDivider(
                color = Color(0xFFEDE7EB),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            ReceiptLine("Nasi goreng", "32.000")

            Spacer(modifier = Modifier.height(8.dp))

            ReceiptLine("Es teh", "8.000")

            Spacer(modifier = Modifier.height(8.dp))

            ReceiptLine("Pajak", "4.000")
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Pastikan struk terlihat jelas",
            fontSize = 12.sp,
            color = Maroon
        )
    }
}

@Composable
private fun ReceiptLine(
    label: String,
    amount: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            color = TextGray
        )

        Text(
            text = amount,
            fontSize = 9.sp,
            color = TextGray
        )
    }
}
