package screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.BackButton
import com.patunganku.app.components.BottomNavigation
import com.patunganku.app.components.HistoryCard
import com.patunganku.app.domain.model.Bill
import com.patunganku.app.state.calculateGrandTotal
import com.patunganku.app.state.isAllPaid
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.*
import kotlin.math.roundToLong

@Composable
fun HistoryScreen(
    bills: List<Bill>,
    onBack: () -> Unit,
    onBillClick: (Bill) -> Unit,
    onHomeClick: () -> Unit,
    onCreateClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Semua") }
    val filters = listOf("Semua", "Belum lunas", "Selesai")

    val filteredBills = remember(bills, searchQuery, selectedFilter) {
        bills.filter { bill ->
            val matchesQuery = bill.title.contains(searchQuery.trim(), ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                "Belum lunas" -> !bill.isAllPaid()
                "Selesai" -> bill.isAllPaid()
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomNavigation(
                selectedTab = "Riwayat",
                onHomeClick = onHomeClick,
                onHistoryClick = {},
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
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BackButton(onClick = onBack)

                Column {
                    Text(
                        text = "Riwayat",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                        color = TextDark
                    )
                    Text(
                        text = "Semua aktivitas patunganmu",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 12.sp,
                        color = TextGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Cari nama patungan...",
                        fontFamily = AnthropicSansFamily,
                        fontSize = 13.sp,
                        color = TextGray
                    )
                },
                textStyle = LocalTextStyle.current.copy(
                    fontFamily = AnthropicSansFamily,
                    fontSize = 13.sp,
                    color = TextDark
                ),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari",
                        tint = TextGray
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Maroon,
                    unfocusedBorderColor = BorderPink,
                    focusedTextColor = TextDark,
                    unfocusedTextColor = TextDark
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { filter ->
                    val isSelected = selectedFilter == filter
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isSelected) Maroon else LightPink,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedFilter = filter }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = filter,
                            fontFamily = AnthropicSansFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White else Maroon
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (filteredBills.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (bills.isEmpty()) {
                            "Belum ada riwayat patungan yang tersimpan."
                        } else {
                            "Tidak ada patungan yang cocok dengan pencarian."
                        },
                        fontFamily = AnthropicSansFamily,
                        fontSize = 13.sp,
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                filteredBills.forEach { bill ->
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