package screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.*
import com.patunganku.app.domain.model.Bill
import com.patunganku.app.state.calculateGrandTotal
import com.patunganku.app.state.isAllPaid
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.*
import kotlin.math.roundToLong

@Composable
fun HomeScreen(
    userName: String = "Diah",
    bills: List<Bill> = emptyList(),
    onScanClick: () -> Unit = {},
    onCreateClick: () -> Unit = {},
    onSummaryClick: (Bill) -> Unit = {},
    onSeeAllHistoryClick: () -> Unit = {},
    onBillClick: (Bill) -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val latestBill = bills.firstOrNull()
    val recentBills = bills.take(3)

    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomNavigation(
                selectedTab = "Home",
                onHomeClick = {},
                onHistoryClick = onSeeAllHistoryClick,
                onProfileClick = onProfileClick
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Halo, $userName! 👋",
                fontFamily = AnthropicSansFamily,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Mau hitung patungan apa hari ini?",
                fontFamily = AnthropicSansFamily,
                fontSize = 13.sp,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(24.dp))

            TotalCard(
                bills = bills,
                onSummaryClick = {
                    latestBill?.let { onSummaryClick(it) }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Mulai patungan",
                fontFamily = AnthropicSansFamily,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuCard(
                    icon = "▧",
                    title = "Scan struk",
                    subtitle = "Kamera atau galeri",
                    background = LightPink,
                    modifier = Modifier.weight(1f),
                    onClick = onScanClick
                )

                MenuCard(
                    icon = "✎",
                    title = "Input manual",
                    subtitle = "Tambah menu sendiri",
                    background = Color(0xFFFFFAFC),
                    modifier = Modifier.weight(1f),
                    onClick = onCreateClick
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Riwayat terbaru",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    color = TextDark
                )

                Text(
                    text = "Lihat semua",
                    fontFamily = AnthropicSansFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Maroon,
                    modifier = Modifier.clickable { onSeeAllHistoryClick() }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (recentBills.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(0.7.dp, BorderPink)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Belum ada riwayat patungan",
                            fontFamily = AnthropicSansFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Mulai dengan Scan struk atau Input manual untuk mencatat sesi patungan pertamamu.",
                            fontFamily = AnthropicSansFamily,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = TextGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                recentBills.forEach { bill ->
                    val initialChar = bill.title.trim().firstOrNull()?.toString() ?: "P"
                    HistoryCard(
                        initial = initialChar,
                        title = bill.title,
                        date = bill.dateTime,
                        amount = formatRupiah(bill.calculateGrandTotal().roundToLong()),
                        memberCount = bill.participants.size,
                        isAllPaid = bill.isAllPaid(),
                        onClick = { onBillClick(bill) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}