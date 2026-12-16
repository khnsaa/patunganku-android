package screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.patunganku.app.domain.model.BillItem
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.*
import kotlin.math.roundToLong

@Composable
fun EditMenuWithTaxScreen(
    title: String,
    items: List<BillItem>,
    taxPercent: Double,
    serviceChargePercent: Double,
    onTitleChange: (String) -> Unit,
    onAddItem: (String, Double) -> Unit,
    onRemoveItem: (String) -> Unit,
    onTaxAndServiceChange: (Double, Double) -> Unit,
    onBack: () -> Unit,
    onContinueToSplit: () -> Unit
) {
    var menuName by remember { mutableStateOf("") }
    var menuPriceRaw by remember { mutableStateOf("") }
    var taxInput by remember(taxPercent) { mutableStateOf(formatPctInput(taxPercent)) }
    var serviceInput by remember(serviceChargePercent) { mutableStateOf(formatPctInput(serviceChargePercent)) }

    val subtotal = items.sumOf { it.price }
    val activeTax = taxInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val activeService = serviceInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val extraCost = subtotal * ((activeTax + activeService) / 100.0)
    val grandTotal = subtotal + extraCost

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
                text = "Detail & Menu",
                fontFamily = AnthropicSansFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = TextDark
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Input Judul Transaksi di Awal
        Text(
            text = "JUDUL TRANSAKSI",
            fontFamily = AnthropicSansFamily,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
            color = TextGray
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "Contoh: Makan di Sora, Kopi Sore...",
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
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Maroon,
                unfocusedBorderColor = BorderPink,
                focusedContainerColor = Color(0xFFFFFCFD),
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "TAMBAH MENU / ITEM",
            fontFamily = AnthropicSansFamily,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
            color = TextGray
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = menuName,
            onValueChange = { menuName = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "Nama menu (contoh: Nasi Goreng)",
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
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Maroon,
                unfocusedBorderColor = BorderPink,
                focusedContainerColor = Color(0xFFFFFCFD),
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = menuPriceRaw,
            onValueChange = { raw ->
                menuPriceRaw = raw.filter { it.isDigit() }
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "Harga (contoh: 32000)",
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
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Maroon,
                unfocusedBorderColor = BorderPink,
                focusedContainerColor = Color(0xFFFFFCFD),
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val priceVal = menuPriceRaw.toDoubleOrNull() ?: 0.0
                if (menuName.isNotBlank() && priceVal > 0.0) {
                    onAddItem(menuName.trim(), priceVal)
                    menuName = ""
                    menuPriceRaw = ""
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LightPink.copy(alpha = 0.75f),
                contentColor = Maroon
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
        ) {
            Text(
                text = "+ Tambah Menu",
                fontFamily = AnthropicSansFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        items.forEach { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderPink),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            fontFamily = AnthropicSansFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )
                        Text(
                            text = formatRupiah(item.price.roundToLong()),
                            fontFamily = AnthropicSansFamily,
                            fontSize = 11.5.sp,
                            color = Maroon
                        )
                    }
                    Text(
                        text = "×",
                        modifier = Modifier
                            .clickable { onRemoveItem(item.id) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        fontFamily = AnthropicSansFamily,
                        fontSize = 17.sp,
                        color = TextGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Pajak & Biaya Layanan Digabung Langsung di Halaman Edit Menu
        Text(
            text = "PAJAK & BIAYA LAYANAN",
            fontFamily = AnthropicSansFamily,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
            color = TextGray
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = taxInput,
                onValueChange = { raw ->
                    val clean = filterDotDecimal(raw)
                    taxInput = clean
                    onTaxAndServiceChange(
                        clean.toDoubleOrNull() ?: 0.0,
                        serviceInput.toDoubleOrNull() ?: 0.0
                    )
                },
                modifier = Modifier.weight(1f),
                label = {
                    Text(
                        text = "Pajak (%)",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 11.sp
                    )
                },
                placeholder = {
                    Text(
                        text = "0",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 12.sp
                    )
                },
                textStyle = LocalTextStyle.current.copy(
                    fontFamily = AnthropicSansFamily,
                    fontSize = 13.sp,
                    color = TextDark
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Maroon,
                    unfocusedBorderColor = BorderPink
                )
            )

            OutlinedTextField(
                value = serviceInput,
                onValueChange = { raw ->
                    val clean = filterDotDecimal(raw)
                    serviceInput = clean
                    onTaxAndServiceChange(
                        taxInput.toDoubleOrNull() ?: 0.0,
                        clean.toDoubleOrNull() ?: 0.0
                    )
                },
                modifier = Modifier.weight(1f),
                label = {
                    Text(
                        text = "Layanan (%)",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 11.sp
                    )
                },
                placeholder = {
                    Text(
                        text = "0",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 12.sp
                    )
                },
                textStyle = LocalTextStyle.current.copy(
                    fontFamily = AnthropicSansFamily,
                    fontSize = 13.sp,
                    color = TextDark
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Maroon,
                    unfocusedBorderColor = BorderPink
                )
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Gunakan tanda titik (.) untuk angka desimal, contoh: 7.5.",
            fontFamily = AnthropicSansFamily,
            fontSize = 10.5.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Ringkasan Total Langsung di Edit Menu
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF8FA)),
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
                        fontWeight = FontWeight.Medium,
                        color = TextDark
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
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
                        text = formatRupiah(extraCost.roundToLong()),
                        fontFamily = AnthropicSansFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextDark
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BorderPink.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total tagihan",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        text = formatRupiah(grandTotal.roundToLong()),
                        fontFamily = AnthropicSansFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Maroon
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = onContinueToSplit,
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
                text = "Lanjut ke Pilih Anggota",
                fontFamily = AnthropicSansFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

private fun formatPctInput(value: Double): String {
    if (value == 0.0) return ""
    val s = value.toString()
    return if (s.endsWith(".0")) s.dropLast(2) else s
}

private fun filterDotDecimal(raw: String): String {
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