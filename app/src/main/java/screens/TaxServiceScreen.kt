package screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.BackButton
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.*
import kotlin.math.roundToLong

@Composable
fun TaxServiceScreen(
    subtotal: Double,
    taxPercent: Double,
    serviceChargePercent: Double,
    onTaxAndServiceChange: (Double, Double) -> Unit,
    onBack: () -> Unit,
    onCalculate: () -> Unit
) {
    var taxInput by remember(taxPercent) { mutableStateOf(formatPct(taxPercent)) }
    var serviceInput by remember(serviceChargePercent) { mutableStateOf(formatPct(serviceChargePercent)) }

    val activeTax = taxInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val activeService = serviceInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val taxAndServiceNominal = subtotal * ((activeTax + activeService) / 100.0)
    val grandTotalPreview = subtotal + taxAndServiceNominal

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
                text = "Pengaturan Biaya",
                fontFamily = AnthropicSansFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = TextDark
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Tambahkan biaya tambahan",
            fontFamily = AnthropicSansFamily,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Atur pajak dan layanan pada tagihan.",
            fontFamily = AnthropicSansFamily,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "PAJAK (%)",
            fontFamily = AnthropicSansFamily,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = taxInput,
            onValueChange = { raw ->
                val clean = filterDecimalDot(raw)
                taxInput = clean
                onTaxAndServiceChange(
                    clean.toDoubleOrNull() ?: 0.0,
                    serviceInput.toDoubleOrNull() ?: 0.0
                )
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "0",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 12.5.sp,
                    color = TextGray
                )
            },
            textStyle = LocalTextStyle.current.copy(
                fontFamily = AnthropicSansFamily,
                fontSize = 13.5.sp,
                color = TextDark
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Maroon,
                unfocusedBorderColor = BorderPink,
                focusedContainerColor = Color(0xFFFFFCFD),
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "BIAYA LAYANAN (%)",
            fontFamily = AnthropicSansFamily,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = serviceInput,
            onValueChange = { raw ->
                val clean = filterDecimalDot(raw)
                serviceInput = clean
                onTaxAndServiceChange(
                    taxInput.toDoubleOrNull() ?: 0.0,
                    clean.toDoubleOrNull() ?: 0.0
                )
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "0",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 12.5.sp,
                    color = TextGray
                )
            },
            textStyle = LocalTextStyle.current.copy(
                fontFamily = AnthropicSansFamily,
                fontSize = 13.5.sp,
                color = TextDark
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Maroon,
                unfocusedBorderColor = BorderPink,
                focusedContainerColor = Color(0xFFFFFCFD),
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Catatan: jika memakai angka desimal/koma, gunakan tanda titik (.), contoh: 7.5.",
            fontFamily = AnthropicSansFamily,
            fontSize = 10.5.sp,
            lineHeight = 15.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LightPink.copy(alpha = 0.65f)),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Cara pembagian biaya",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Maroon
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Biaya tambahan dibagikan sesuai porsi belanja masing-masing anggota.",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = TextGray
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Contoh perhitungan",
            fontFamily = AnthropicSansFamily,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderPink),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Subtotal menu",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 12.sp,
                        color = TextGray
                    )
                    Text(
                        text = formatRupiah(subtotal.roundToLong()),
                        fontFamily = AnthropicSansFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Pajak + layanan",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 12.sp,
                        color = TextGray
                    )
                    Text(
                        text = formatRupiah(taxAndServiceNominal.roundToLong()),
                        fontFamily = AnthropicSansFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = BorderPink.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total sementara",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        text = formatRupiah(grandTotalPreview.roundToLong()),
                        fontFamily = AnthropicSansFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                        color = Maroon
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                onTaxAndServiceChange(activeTax, activeService)
                onCalculate()
            },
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
                text = "Hitung Tagihan",
                fontFamily = AnthropicSansFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

private fun formatPct(value: Double): String {
    if (value == 0.0) return ""
    val s = value.toString()
    return if (s.endsWith(".0")) s.dropLast(2) else s
}

private fun filterDecimalDot(raw: String): String {
    val normalized = raw.replace(',', '.')
    val sb = StringBuilder()
    var dotUsed = false
    for (c in normalized) {
        when {
            c.isDigit() -> sb.append(c)
            c == '.' && !dotUsed -> {
                sb.append(c)
                dotUsed = true
            }
        }
    }
    return sb.toString()
}