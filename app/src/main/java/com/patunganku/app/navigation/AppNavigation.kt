package com.patunganku.app.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.patunganku.app.domain.model.Bill
import com.patunganku.app.screens.SplitScreen
import com.patunganku.app.screens.SummaryScreen
import com.patunganku.app.state.PatunganState
import screens.AssignMenuScreen
import screens.PaymentStatusScreen
import screens.SplitMethodScreen
import screens.TaxServiceScreen

object ScreenRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val SCAN = "scan"
    const val CAMERA = "camera"
    const val OCR_RESULT = "ocr_result"
    const val EDIT_MENU = "edit_menu"
    const val SPLIT_MEMBERS = "split_members"
    const val ASSIGN_MENU = "assign_menu"
    const val SPLIT_METHOD = "split_method"
    const val TAX_SERVICE = "tax_service"
    const val SUMMARY = "summary"
    const val PAYMENT_STATUS = "payment_status"
    const val HISTORY = "history"
    const val HISTORY_DETAIL = "history_detail/{billId}"

    fun historyDetail(billId: String) = "history_detail/$billId"
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val patunganState = remember { PatunganState(context, scope) }
    val activeBill = remember { mutableStateOf<Bill?>(null) }

    fun finalizeBillAndOpenSummary() {
        val completedBill = patunganState.buildCurrentBill()
        activeBill.value = completedBill
        patunganState.saveBillToHistory(completedBill)
        navController.navigate(ScreenRoutes.SUMMARY)
    }

    NavHost(
        navController = navController,
        startDestination = ScreenRoutes.SPLASH
    ) {
        // --- MODUL 1: SPLASH, HOME & SCAN STRUK ---
        composable(ScreenRoutes.SPLASH) {
            PlaceholderScreen(
                title = "Splash Screen",
                nextLabel = "Masuk ke Home",
                onNext = {
                    navController.navigate(ScreenRoutes.HOME) {
                        popUpTo(ScreenRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(ScreenRoutes.HOME) {
            PlaceholderScreen(
                title = "Home — PatunganKu",
                nextLabel = "Mulai Scan Struk",
                onNext = { navController.navigate(ScreenRoutes.SCAN) }
            )
        }

        composable(ScreenRoutes.SCAN) {
            PlaceholderScreen(
                title = "Scan Struk (Kamera / Galeri)",
                nextLabel = "Buka Kamera",
                onNext = { navController.navigate(ScreenRoutes.CAMERA) }
            )
        }

        composable(ScreenRoutes.CAMERA) {
            PlaceholderScreen(
                title = "Ambil Foto Struk",
                nextLabel = "Lihat Hasil OCR",
                onNext = { navController.navigate(ScreenRoutes.OCR_RESULT) }
            )
        }

        composable(ScreenRoutes.OCR_RESULT) {
            PlaceholderScreen(
                title = "Hasil OCR",
                nextLabel = "Lanjut ke Edit Menu",
                onNext = { navController.navigate(ScreenRoutes.EDIT_MENU) }
            )
        }

        composable(ScreenRoutes.EDIT_MENU) {
            PlaceholderScreen(
                title = "Edit Menu",
                nextLabel = "Lanjut ke Split",
                onNext = {
                    if (patunganState.draftItems.isEmpty()) {
                        patunganState.addManualItem("Nasi Goreng Spesial", 35000.0)
                        patunganState.addManualItem("Ayam Bakar Madu", 45000.0)
                        patunganState.addManualItem("Es Teh Manis (2x)", 16000.0)
                    }
                    navController.navigate(ScreenRoutes.SPLIT_MEMBERS)
                }
            )
        }

        // --- MODUL 2: SPLIT ANGGOTA, METODE, PILIH MENU & BIAYA ---
        composable(ScreenRoutes.SPLIT_MEMBERS) {
            SplitScreen(
                participants = patunganState.draftParticipants,
                onAddParticipant = patunganState::addParticipant,
                onRemoveParticipant = patunganState::removeParticipant,
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(ScreenRoutes.SPLIT_METHOD) }
            )
        }

        composable(ScreenRoutes.SPLIT_METHOD) {
            SplitMethodScreen(
                isEqualSplit = patunganState.isEqualSplit,
                onSelectEqualSplit = patunganState::updateEqualSplit,
                onBack = { navController.popBackStack() },
                onGoToAssignMenu = { navController.navigate(ScreenRoutes.ASSIGN_MENU) },
                onGoToSummary = { finalizeBillAndOpenSummary() }
            )
        }

        composable(ScreenRoutes.ASSIGN_MENU) {
            AssignMenuScreen(
                participants = patunganState.draftParticipants,
                items = patunganState.draftItems,
                onToggleItemParticipant = patunganState::toggleItemParticipant,
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(ScreenRoutes.TAX_SERVICE) }
            )
        }

        composable(ScreenRoutes.TAX_SERVICE) {
            TaxServiceScreen(
                subtotal = patunganState.draftSubtotal,
                taxPercent = patunganState.taxPercent,
                serviceChargePercent = patunganState.serviceChargePercent,
                onTaxAndServiceChange = patunganState::updateTaxAndService,
                onBack = { navController.popBackStack() },
                onCalculate = { finalizeBillAndOpenSummary() }
            )
        }

        // --- MODUL 3: RINGKASAN, STATUS PEMBAYARAN & RIWAYAT ---
        composable(ScreenRoutes.SUMMARY) {
            val currentBill = activeBill.value
            val paymentMap = currentBill?.participants?.associate { it.id to it.isPaid } ?: emptyMap()

            SummaryScreen(
                bill = currentBill,
                summaries = patunganState.draftSummaries,
                paymentStatuses = paymentMap,
                onStatusToggle = { participantId ->
                    val target = activeBill.value ?: return@SummaryScreen
                    val updatedParticipants = target.participants.map { p ->
                        if (p.id == participantId) p.copy(isPaid = !p.isPaid) else p
                    }
                    val updatedBill = target.copy(participants = updatedParticipants)
                    activeBill.value = updatedBill
                    patunganState.saveBillToHistory(updatedBill)
                },
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(ScreenRoutes.PAYMENT_STATUS) }
            )
        }

        composable(ScreenRoutes.PAYMENT_STATUS) {
            PaymentStatusScreen(
                bill = activeBill.value,
                summaries = patunganState.draftSummaries,
                onTogglePaid = { participantId ->
                    val target = activeBill.value ?: return@PaymentStatusScreen
                    val updatedParticipants = target.participants.map { p ->
                        if (p.id == participantId) p.copy(isPaid = !p.isPaid) else p
                    }
                    val updatedBill = target.copy(participants = updatedParticipants)
                    activeBill.value = updatedBill
                    patunganState.saveBillToHistory(updatedBill)
                },
                onSaveHistory = {
                    val billToSave = activeBill.value ?: patunganState.buildCurrentBill()
                    activeBill.value = billToSave
                    patunganState.saveBillToHistory(billToSave)
                },
                onGoHome = {
                    navController.navigate(ScreenRoutes.HOME) {
                        popUpTo(ScreenRoutes.HOME) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.HISTORY) {
            PlaceholderScreen(
                title = "Riwayat Patungan",
                nextLabel = "Buka Detail Riwayat",
                onNext = { navController.navigate(ScreenRoutes.historyDetail("demo-1")) }
            )
        }

        composable(ScreenRoutes.HISTORY_DETAIL) { backStackEntry ->
            val billId = backStackEntry.arguments?.getString("billId") ?: "-"
            PlaceholderScreen(
                title = "Detail Riwayat (ID: $billId)",
                nextLabel = "Kembali ke Home",
                onNext = {
                    navController.navigate(ScreenRoutes.HOME) {
                        popUpTo(ScreenRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    nextLabel: String,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onNext) {
            Text(text = nextLabel)
        }
    }
}