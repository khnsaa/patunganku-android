package screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.BackButton
import com.patunganku.app.domain.model.BillItem
import com.patunganku.app.ocr.ReceiptOcrProcessor
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.*
import kotlin.math.roundToLong

@Composable
fun OcrResultScreen(
    imageUri: Uri?,
    detectedItems: List<BillItem>,
    isLoading: Boolean,
    errorMessage: String?,
    onStartOcr: () -> Unit,
    onOcrSuccess: (List<BillItem>) -> Unit,
    onOcrError: (String) -> Unit,
    onBack: () -> Unit,
    onContinueToEdit: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(imageUri) {
        if (imageUri != null) {
            onStartOcr()
            ReceiptOcrProcessor.processReceiptUri(
                context = context,
                imageUri = imageUri,
                onSuccess = { items, _ ->
                    onOcrSuccess(items)
                },
                onError = { err ->
                    onOcrError(err)
                }
            )
        }
    }

    val subtotal = detectedItems.sumOf { it.price }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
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
                text = "Hasil Scan Struk",
                fontFamily = AnthropicSansFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = TextDark
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (isLoading) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderPink)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Maroon)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Membaca teks pada struk...",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Diproses langsung di perangkat secara offline",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 12.sp,
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else if (!errorMessage.isNullOrBlank()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderPink)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Struk belum terbaca",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage,
                        fontFamily = AnthropicSansFamily,
                        fontSize = 12.sp,
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Maroon)
                    ) {
                        Text(
                            text = "Foto Ulang Struk",
                            fontFamily = AnthropicSansFamily,
                            color = Maroon,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onContinueToEdit,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Maroon)
                    ) {
                        Text(
                            text = "Input Menu Manual",
                            fontFamily = AnthropicSansFamily,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            Text(
                text = if (detectedItems.isNotEmpty()) "Menu berhasil dibaca!" else "Tidak ada menu terdeteksi",
                fontFamily = AnthropicSansFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Hasil pembacaan teks dari struk.",
                fontFamily = AnthropicSansFamily,
                fontSize = 13.sp,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            val bannerBg = if (detectedItems.isNotEmpty()) Color(0xFFE9F8EF) else Color(0xFFFFF4E5)
            val bannerTint = if (detectedItems.isNotEmpty()) Color(0xFF1F8B4D) else Color(0xFFC25E00)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(containerColor = bannerBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (detectedItems.isNotEmpty()) Icons.Default.CheckCircle else Icons.Default.Info,
                            contentDescription = null,
                            tint = bannerTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Scan selesai",
                            fontFamily = AnthropicSansFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "${detectedItems.size} menu terdeteksi dari struk",
                            fontFamily = AnthropicSansFamily,
                            fontSize = 11.sp,
                            color = bannerTint,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hasil ekstraksi",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                Text(
                    text = "${detectedItems.size} item",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextGray
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (detectedItems.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(0.8.dp, BorderPink)
                ) {
                    Text(
                        text = "Sistem belum menemukan baris nama menu & harga yang cocok. Coba foto ulang dengan posisi struk tegak & jarak lebih dekat, atau lanjut ke Edit Menu.",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = TextGray,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                detectedItems.forEach { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(0.8.dp, BorderPink)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontFamily = AnthropicSansFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Terdeteksi dari struk",
                                    fontFamily = AnthropicSansFamily,
                                    fontSize = 10.sp,
                                    color = TextGray
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = formatRupiah(item.price.roundToLong()),
                                fontFamily = AnthropicSansFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Maroon
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = LightPink)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Subtotal menu",
                            fontFamily = AnthropicSansFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = formatRupiah(subtotal.roundToLong()),
                            fontFamily = AnthropicSansFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Maroon
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "• Periksa kembali data hasil scan. Jika ada yang keliru, lanjutkan ke Detail & Menu.",
                fontFamily = AnthropicSansFamily,
                fontSize = 11.sp,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onContinueToEdit,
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
                    text = "Lanjut ke Detail & Menu",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (detectedItems.isEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Maroon)
                ) {
                    Text(
                        text = "Foto Ulang Struk",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Maroon
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}