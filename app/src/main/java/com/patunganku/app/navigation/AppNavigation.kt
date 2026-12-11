package com.patunganku.app.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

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
                onNext = { navController.navigate(ScreenRoutes.SPLIT_MEMBERS) }
            )
        }

        // --- MODUL 2: SPLIT ANGGOTA, PILIH MENU, METODE & BIAYA ---
        composable(ScreenRoutes.SPLIT_MEMBERS) {
            PlaceholderScreen(
                title = "Split — Siapa Saja yang Ikut?",
                nextLabel = "Pilih Menu Setiap Anggota",
                onNext = { navController.navigate(ScreenRoutes.ASSIGN_MENU) }
            )
        }

        composable(ScreenRoutes.ASSIGN_MENU) {
            PlaceholderScreen(
                title = "Pilih Menu Tiap Orang",
                nextLabel = "Lanjut ke Metode Split",
                onNext = { navController.navigate(ScreenRoutes.SPLIT_METHOD) }
            )
        }

        composable(ScreenRoutes.SPLIT_METHOD) {
            PlaceholderScreen(
                title = "Metode Split (Bagi Rata / Per Menu)",
                nextLabel = "Lanjut ke Pengaturan Biaya",
                onNext = { navController.navigate(ScreenRoutes.TAX_SERVICE) }
            )
        }

        composable(ScreenRoutes.TAX_SERVICE) {
            PlaceholderScreen(
                title = "Pengaturan Biaya (Pajak & Layanan)",
                nextLabel = "Hitung Tagihan",
                onNext = { navController.navigate(ScreenRoutes.SUMMARY) }
            )
        }

        // --- MODUL 3: RINGKASAN, STATUS PEMBAYARAN & RIWAYAT ---
        composable(ScreenRoutes.SUMMARY) {
            PlaceholderScreen(
                title = "Ringkasan Tagihan per Orang",
                nextLabel = "Lanjut ke Status Pembayaran",
                onNext = { navController.navigate(ScreenRoutes.PAYMENT_STATUS) }
            )
        }

        composable(ScreenRoutes.PAYMENT_STATUS) {
            PlaceholderScreen(
                title = "Status Pembayaran & Share WhatsApp",
                nextLabel = "Lihat Semua Riwayat",
                onNext = { navController.navigate(ScreenRoutes.HISTORY) }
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

/**
 * Layar sementara untuk menguji alur navigasi sebelum layar asli tiap modul digabungkan.
 */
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