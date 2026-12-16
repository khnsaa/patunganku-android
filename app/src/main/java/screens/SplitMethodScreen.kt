package screens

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
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.*

@Composable
fun SplitMethodScreen(
    isEqualSplit: Boolean,
    onSelectEqualSplit: (Boolean) -> Unit,
    onBack: () -> Unit,
    onGoToAssignMenu: () -> Unit,
    onGoToSummary: () -> Unit
) {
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
                text = "Metode Bagi",
                fontFamily = AnthropicSansFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = TextDark
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Bagaimana tagihan dibagi?",
            fontFamily = AnthropicSansFamily,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Pilih Bagi rata untuk langsung ke ringkasan, atau Bagi per menu untuk memilih pesanan tiap orang.",
            fontFamily = AnthropicSansFamily,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(22.dp))

        SplitChoiceCard(
            title = "Bagi rata",
            subtitle = "Total tagihan dibagi sama rata untuk semua anggota.",
            selected = isEqualSplit,
            onClick = { onSelectEqualSplit(true) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        SplitChoiceCard(
            title = "Bagi per menu",
            subtitle = "Atur menu yang dimakan tiap anggota terlebih dahulu.",
            selected = !isEqualSplit,
            onClick = { onSelectEqualSplit(false) }
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (isEqualSplit) {
                    onGoToSummary()
                } else {
                    onGoToAssignMenu()
                }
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
                text = if (isEqualSplit) "Lihat Ringkasan" else "Lanjut ke Pilih Menu",
                fontFamily = AnthropicSansFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun SplitChoiceCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (selected) LightPink.copy(alpha = 0.65f) else Color.White
    val borderColor = if (selected) Maroon.copy(alpha = 0.35f) else BorderPink

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        color = if (selected) Maroon else Color.White,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color.White, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = AnthropicSansFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    color = if (selected) Maroon else TextDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontFamily = AnthropicSansFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = TextGray
                )
            }

            if (selected) {
                Text(
                    text = "✓",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Maroon
                )
            }
        }
    }
}