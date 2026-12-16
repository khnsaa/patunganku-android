package com.patunganku.app

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.domain.model.Bill
import com.patunganku.app.screens.*
import com.patunganku.app.state.PatunganState
import com.patunganku.app.state.calculateGrandTotal
import com.patunganku.app.ui.theme.AnthropicSansFamily
import com.patunganku.app.utils.formatRupiah
import kotlin.math.roundToLong
import screens.AssignMenuScreen
import screens.EditMenuWithTaxScreen
import screens.HistoryScreen
import screens.HomeScreen
import screens.OcrResultScreen
import screens.PaymentStatusScreen
import screens.SplitMethodScreen
import screens.TaxServiceScreen

private val DeepPurpleCard = Color(0xFF1E0E38)
private val DeepPurpleBorder = Color(0xFF3B1E6B)
private val SoftLavenderText = Color(0xFFDCC8FF)

private enum class AppPage(val stepOrder: Int) {
    SPLASH(0),
    CREATE_NAME(1),
    HOME(2),
    SCAN(3),
    CAMERA(4),
    OCR_RESULT(5),
    EDIT_MENU(6),
    SPLIT(7),
    SPLIT_METHOD(8),
    ASSIGN_MENU(9),
    TAX_SERVICE(10),
    SUMMARY(11),
    PAYMENT_STATUS(12),
    HISTORY(13),
    HISTORY_DETAIL(14)
}

@Composable
fun PatunganKuTotalCard(
    bills: List<Bill>,
    onSummaryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalAllBills = bills.sumOf { bill ->
        bill.calculateGrandTotal().roundToLong()
    }

    val unpaidBillCount = bills.count { bill ->
        bill.participants.any { !it.isPaid }
    }

    val hasBills = bills.isNotEmpty()

    Card(
        modifier = modifier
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

@Composable
fun PatunganKuApp() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val patunganState = remember {
        PatunganState(context = context, scope = coroutineScope)
    }

    val savedBills by patunganState.savedBillsFlow.collectAsState(initial = emptyList())

    val preferences = remember {
        context.getSharedPreferences(
            "patunganku_preferences",
            Context.MODE_PRIVATE
        )
    }

    var userName by remember {
        mutableStateOf(
            preferences.getString("user_name", "Diah") ?: "Diah"
        )
    }

    var currentPage by remember {
        mutableStateOf(AppPage.SPLASH)
    }

    var selectedHistoryBillId by remember {
        mutableStateOf<String?>(null)
    }

    var historyDetailFromHome by remember {
        mutableStateOf(false)
    }

    var currentCalculatedBill by remember {
        mutableStateOf<Bill?>(null)
    }

    val paymentStatuses = remember {
        mutableStateMapOf<String, Boolean>()
    }

    fun finalizeAndOpenSummary() {
        val builtBill = patunganState.buildCurrentBill()
        currentCalculatedBill = builtBill
        paymentStatuses.clear()
        builtBill.participants.forEach { participant ->
            paymentStatuses[participant.id] = participant.isPaid
        }
        patunganState.saveBillToHistory(builtBill)
        currentPage = AppPage.SUMMARY
    }

    fun leaveHistoryDetail() {
        currentPage = if (historyDetailFromHome) {
            AppPage.HOME
        } else {
            AppPage.HISTORY
        }
    }

    BackHandler(enabled = currentPage != AppPage.HOME && currentPage != AppPage.SPLASH) {
        currentPage = when (currentPage) {
            AppPage.CREATE_NAME -> AppPage.SPLASH
            AppPage.SCAN -> AppPage.HOME
            AppPage.CAMERA -> AppPage.SCAN
            AppPage.OCR_RESULT -> AppPage.SCAN
            AppPage.EDIT_MENU -> if (patunganState.capturedImageUri != null) AppPage.OCR_RESULT else AppPage.HOME
            AppPage.HISTORY -> AppPage.HOME
            AppPage.HISTORY_DETAIL -> if (historyDetailFromHome) AppPage.HOME else AppPage.HISTORY
            AppPage.SPLIT -> AppPage.EDIT_MENU
            AppPage.SPLIT_METHOD -> AppPage.SPLIT
            AppPage.ASSIGN_MENU -> AppPage.SPLIT_METHOD
            AppPage.TAX_SERVICE -> if (patunganState.isEqualSplit) AppPage.SPLIT_METHOD else AppPage.ASSIGN_MENU
            AppPage.SUMMARY -> AppPage.TAX_SERVICE
            AppPage.PAYMENT_STATUS -> AppPage.SUMMARY
            AppPage.SPLASH -> AppPage.SPLASH
            AppPage.HOME -> AppPage.HOME
        }
    }

    AnimatedContent(
        targetState = currentPage,
        label = "PatunganPageTransition",
        transitionSpec = {
            val goingForward = targetState.stepOrder >= initialState.stepOrder
            val directionFactor = if (goingForward) 1 else -1

            (slideInHorizontally(
                animationSpec = tween(durationMillis = 280),
                initialOffsetX = { fullWidth -> directionFactor * (fullWidth / 5) }
            ) + fadeIn(animationSpec = tween(durationMillis = 240))) togetherWith
                    (slideOutHorizontally(
                        animationSpec = tween(durationMillis = 240),
                        targetOffsetX = { fullWidth -> -directionFactor * (fullWidth / 6) }
                    ) + fadeOut(animationSpec = tween(durationMillis = 180)))
        }
    ) { page ->
        when (page) {
            AppPage.SPLASH -> SplashScreen(
                onNext = {
                    currentPage = if (userName.isBlank()) {
                        AppPage.CREATE_NAME
                    } else {
                        AppPage.HOME
                    }
                }
            )

            AppPage.CREATE_NAME -> CreateNameScreen(
                onNext = { name ->
                    val cleanedName = name.trim()
                    if (cleanedName.isNotEmpty()) {
                        preferences.edit()
                            .putString("user_name", cleanedName)
                            .apply()

                        userName = cleanedName
                        currentPage = AppPage.HOME
                    }
                }
            )

            AppPage.HOME -> HomeScreen(
                userName = userName.ifBlank { "Diah" },
                bills = savedBills,
                onScanClick = {
                    patunganState.resetDraft("Patungan Scan Struk")
                    currentPage = AppPage.SCAN
                },
                onCreateClick = {
                    patunganState.resetDraft("")
                    currentPage = AppPage.EDIT_MENU
                },
                onSummaryClick = { latestBill ->
                    selectedHistoryBillId = latestBill.id
                    historyDetailFromHome = true
                    currentPage = AppPage.HISTORY_DETAIL
                },
                onSeeAllHistoryClick = {
                    currentPage = AppPage.HISTORY
                },
                onBillClick = { bill ->
                    selectedHistoryBillId = bill.id
                    historyDetailFromHome = true
                    currentPage = AppPage.HISTORY_DETAIL
                },
                onProfileClick = {
                    currentPage = AppPage.CREATE_NAME
                }
            )

            AppPage.SCAN -> ScanStrukScreen(
                onBack = {
                    currentPage = AppPage.HOME
                },
                onOpenCamera = {
                    currentPage = AppPage.CAMERA
                },
                onImageSelected = { uri ->
                    patunganState.setImageUri(uri)
                    currentPage = AppPage.OCR_RESULT
                }
            )

            AppPage.CAMERA -> CameraScreen(
                onBack = {
                    currentPage = AppPage.SCAN
                },
                onPhotoCaptured = { uri ->
                    patunganState.setImageUri(uri)
                    currentPage = AppPage.OCR_RESULT
                }
            )

            AppPage.OCR_RESULT -> OcrResultScreen(
                imageUri = patunganState.capturedImageUri,
                detectedItems = patunganState.draftItems,
                isLoading = patunganState.isOcrLoading,
                errorMessage = patunganState.ocrErrorMessage,
                onStartOcr = {
                    patunganState.setOcrProcessing(true)
                },
                onOcrSuccess = { items ->
                    patunganState.setItemsFromOcr(items)
                },
                onOcrError = { message ->
                    patunganState.setOcrError(message)
                },
                onBack = {
                    currentPage = AppPage.SCAN
                },
                onContinueToEdit = {
                    currentPage = AppPage.EDIT_MENU
                }
            )

            AppPage.EDIT_MENU -> EditMenuWithTaxScreen(
                title = patunganState.draftTitle,
                items = patunganState.draftItems,
                taxPercent = patunganState.taxPercent,
                serviceChargePercent = patunganState.serviceChargePercent,
                onTitleChange = { newTitle ->
                    patunganState.updateTitle(newTitle)
                },
                onAddItem = { name, price ->
                    patunganState.addManualItem(name, price)
                },
                onRemoveItem = { id ->
                    patunganState.removeManualItem(id)
                },
                onTaxAndServiceChange = { tax, service ->
                    patunganState.updateTaxAndService(tax, service)
                },
                onBack = {
                    currentPage = if (patunganState.capturedImageUri != null) {
                        AppPage.OCR_RESULT
                    } else {
                        AppPage.HOME
                    }
                },
                onContinueToSplit = {
                    currentPage = AppPage.SPLIT
                }
            )

            AppPage.HISTORY -> HistoryScreen(
                bills = savedBills,
                onBack = {
                    currentPage = AppPage.HOME
                },
                onBillClick = { bill ->
                    selectedHistoryBillId = bill.id
                    historyDetailFromHome = false
                    currentPage = AppPage.HISTORY_DETAIL
                },
                onHomeClick = {
                    currentPage = AppPage.HOME
                },
                onCreateClick = {
                    patunganState.resetDraft("")
                    currentPage = AppPage.EDIT_MENU
                },
                onProfileClick = {
                    currentPage = AppPage.CREATE_NAME
                }
            )

            AppPage.HISTORY_DETAIL -> {
                val detailBill = savedBills.find { it.id == selectedHistoryBillId }
                if (detailBill != null) {
                    HistoryDetailScreen(
                        bill = detailBill,
                        onBack = {
                            leaveHistoryDetail()
                        },
                        onTogglePaid = { participantId ->
                            patunganState.togglePaidStatus(detailBill.id, participantId)
                        },
                        onDeleteBill = {
                            patunganState.deleteBillFromHistory(detailBill.id)
                            selectedHistoryBillId = null
                            Toast.makeText(
                                context,
                                "Riwayat patungan dihapus.",
                                Toast.LENGTH_SHORT
                            ).show()
                            leaveHistoryDetail()
                        }
                    )
                } else {
                    LaunchedEffect(Unit) {
                        leaveHistoryDetail()
                    }
                }
            }

            AppPage.SPLIT -> SplitScreen(
                participants = patunganState.draftParticipants,
                activeUserName = userName.ifBlank { "Diah" },
                onAddParticipant = { name ->
                    patunganState.addParticipant(name)
                },
                onRemoveParticipant = { participantId ->
                    patunganState.removeParticipant(participantId)
                },
                onBack = {
                    currentPage = AppPage.EDIT_MENU
                },
                onContinue = {
                    currentPage = AppPage.SPLIT_METHOD
                }
            )

            AppPage.SPLIT_METHOD -> SplitMethodScreen(
                isEqualSplit = patunganState.isEqualSplit,
                onSelectEqualSplit = { equal ->
                    patunganState.updateEqualSplit(equal)
                },
                onBack = {
                    currentPage = AppPage.SPLIT
                },
                onGoToAssignMenu = {
                    currentPage = AppPage.ASSIGN_MENU
                },
                onGoToSummary = {
                    finalizeAndOpenSummary()
                }
            )

            AppPage.ASSIGN_MENU -> AssignMenuScreen(
                participants = patunganState.draftParticipants,
                items = patunganState.draftItems,
                onToggleItemParticipant = { itemId, participantId ->
                    patunganState.toggleItemParticipant(itemId, participantId)
                },
                onBack = {
                    currentPage = AppPage.SPLIT_METHOD
                },
                onContinue = {
                    finalizeAndOpenSummary()
                }
            )

            AppPage.TAX_SERVICE -> TaxServiceScreen(
                subtotal = patunganState.draftSubtotal,
                taxPercent = patunganState.taxPercent,
                serviceChargePercent = patunganState.serviceChargePercent,
                onTaxAndServiceChange = { tax, service ->
                    patunganState.updateTaxAndService(tax, service)
                },
                onBack = {
                    currentPage = if (patunganState.isEqualSplit) {
                        AppPage.SPLIT_METHOD
                    } else {
                        AppPage.ASSIGN_MENU
                    }
                },
                onCalculate = {
                    finalizeAndOpenSummary()
                }
            )

            AppPage.SUMMARY -> SummaryScreen(
                bill = currentCalculatedBill,
                summaries = patunganState.draftSummaries,
                paymentStatuses = paymentStatuses,
                onStatusToggle = { participantId ->
                    val next = !(paymentStatuses[participantId] ?: false)
                    paymentStatuses[participantId] = next
                    currentCalculatedBill = currentCalculatedBill?.copy(
                        participants = currentCalculatedBill?.participants?.map { p ->
                            if (p.id == participantId) p.copy(isPaid = next) else p
                        } ?: emptyList()
                    )
                    Toast.makeText(
                        context,
                        "Status pembayaran berhasil diperbarui.",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onBack = {
                    currentPage = if (patunganState.isEqualSplit) {
                        AppPage.SPLIT_METHOD
                    } else {
                        AppPage.ASSIGN_MENU
                    }
                },
                onContinue = {
                    currentPage = AppPage.PAYMENT_STATUS
                }
            )

            AppPage.PAYMENT_STATUS -> PaymentStatusScreen(
                bill = currentCalculatedBill,
                summaries = patunganState.draftSummaries,
                onTogglePaid = { participantId ->
                    val next = !(paymentStatuses[participantId] ?: false)
                    paymentStatuses[participantId] = next
                    currentCalculatedBill = currentCalculatedBill?.copy(
                        participants = currentCalculatedBill?.participants?.map { p ->
                            if (p.id == participantId) p.copy(isPaid = next) else p
                        } ?: emptyList()
                    )
                    Toast.makeText(
                        context,
                        "Status pembayaran berhasil diperbarui.",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onSaveHistory = {
                    val billToSave = currentCalculatedBill ?: patunganState.buildCurrentBill()
                    val updatedBill = billToSave.copy(
                        participants = billToSave.participants.map { p ->
                            p.copy(isPaid = paymentStatuses[p.id] ?: p.isPaid)
                        }
                    )
                    currentCalculatedBill = updatedBill
                    patunganState.saveBillToHistory(updatedBill)
                },
                onGoHome = {
                    currentPage = AppPage.HOME
                },
                onBack = {
                    currentPage = AppPage.SUMMARY
                }
            )
        }
    }
}