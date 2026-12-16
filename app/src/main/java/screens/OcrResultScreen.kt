package screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.BackButton
import com.patunganku.app.domain.model.BillItem
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.*
import java.util.UUID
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
    LaunchedEffect(imageUri) {
        if (imageUri != null && detectedItems.isEmpty() && !isLoading && errorMessage == null) {
            onStartOcr()
            onOcrSuccess(
                listOf(
                    BillItem(
                        id = UUID.randomUUID().toString(),
                        name = "Menu Struk 1",
                        price = 25000.0
                    ),
                    BillItem(
                        id = UUID.randomUUID().toString(),
                        name = "Menu Struk 2",
                        price = 18000.0
                    )
                )
            )
        }
    }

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

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Periksa item yang terbaca",
            fontFamily = AnthropicSansFamily,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (imageUri != null) {
                "Foto terpilih: ${imageUri.lastPathSegment ?: "struk"}"
            } else {
                "Kamu bisa melanjutkan ke editor menu untuk menambah atau mengubah item secara manual."
            },
            fontFamily = AnthropicSansFamily,
            fontSize = 12.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(18.dp))

        when {
            isLoading -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Maroon,
                        strokeWidth = 2.5.dp
                    )
                    Text(
                        text = "Membaca daftar menu dari struk...",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 13.sp,
                        color = TextGray
                    )
                }
            }

            errorMessage != null -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = LightPink.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, Maroon.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = errorMessage,
                            fontFamily = AnthropicSansFamily,
                            fontSize = 12.5.sp,
                            color = Maroon
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(onClick = { onOcrError("") }) {
                            Text(
                                text = "Lanjut edit manual",
                                fontFamily = AnthropicSansFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Maroon
                            )
                        }
                    }
                }
            }

            detectedItems.isEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderPink)
                ) {
                    Text(
                        text = "Belum ada item otomatis. Tekan tombol di bawah untuk menambah menu di halaman detail & menu.",
                        modifier = Modifier.padding(16.dp),
                        fontFamily = AnthropicSansFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = TextGray
                    )
                }
            }

            else -> {
                detectedItems.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, BorderPink)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 15.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.name,
                                fontFamily = AnthropicSansFamily,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextDark
                            )
                            Text(
                                text = formatRupiah(item.price.roundToLong()),
                                fontFamily = AnthropicSansFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Maroon
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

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

        Spacer(modifier = Modifier.height(28.dp))
    }
}