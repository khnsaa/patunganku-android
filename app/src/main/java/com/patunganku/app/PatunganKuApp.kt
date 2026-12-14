package com.patunganku.app

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.patunganku.app.screens.*
import com.patunganku.app.state.PatunganState

private enum class AppPage {
    SPLASH,
    CREATE_NAME,
    HOME,
    SCAN,
    CAMERA,
    OCR_RESULT,
    EDIT_MENU,
    HISTORY,
    HISTORY_DETAIL,
    SPLIT,
    SUMMARY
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
            preferences.getString("user_name", "") ?: ""
        )
    }

    var currentPage by remember {
        mutableStateOf(AppPage.SPLASH)
    }

    var selectedHistoryBillId by remember {
        mutableStateOf<String?>(null)
    }

    var paymentStatuses by remember {
        mutableStateOf(
            mapOf(
                "Devi" to preferences.getBoolean("payment_Devi", false),
                "Alya" to preferences.getBoolean("payment_Alya", false),
                "Nadia" to preferences.getBoolean("payment_Nadia", false),
                "Rizky" to preferences.getBoolean("payment_Rizky", false)
            )
        )
    }

    BackHandler(enabled = currentPage != AppPage.HOME && currentPage != AppPage.SPLASH) {
        currentPage = when (currentPage) {
            AppPage.CREATE_NAME -> AppPage.SPLASH
            AppPage.SCAN -> AppPage.HOME
            AppPage.CAMERA -> AppPage.SCAN
            AppPage.OCR_RESULT -> AppPage.SCAN
            AppPage.EDIT_MENU -> if (patunganState.capturedImageUri != null) AppPage.OCR_RESULT else AppPage.HOME
            AppPage.HISTORY -> AppPage.HOME
            AppPage.HISTORY_DETAIL -> AppPage.HISTORY
            AppPage.SPLIT -> AppPage.EDIT_MENU
            AppPage.SUMMARY -> AppPage.HOME
            AppPage.SPLASH -> AppPage.SPLASH
            AppPage.HOME -> AppPage.HOME
        }
    }

    when (currentPage) {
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
            userName = userName,
            bills = savedBills,
            onScanClick = {
                patunganState.resetDraft("Patungan Scan Struk")
                currentPage = AppPage.SCAN
            },
            onCreateClick = {
                patunganState.resetDraft("Patungan Baru")
                currentPage = AppPage.EDIT_MENU
            },
            onSummaryClick = { latestBill ->
                selectedHistoryBillId = latestBill.id
                currentPage = AppPage.HISTORY_DETAIL
            },
            onSeeAllHistoryClick = {
                currentPage = AppPage.HISTORY
            },
            onBillClick = { bill ->
                selectedHistoryBillId = bill.id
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

        AppPage.EDIT_MENU -> EditMenuScreen(
            items = patunganState.draftItems,
            onAddItem = { name, price ->
                patunganState.addManualItem(name, price)
            },
            onUpdateItem = { id, name, price ->
                patunganState.updateManualItem(id, name, price)
            },
            onRemoveItem = { id ->
                patunganState.removeManualItem(id)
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
                currentPage = AppPage.HISTORY_DETAIL
            },
            onHomeClick = {
                currentPage = AppPage.HOME
            },
            onCreateClick = {
                patunganState.resetDraft("Patungan Baru")
                currentPage = AppPage.EDIT_MENU
            },
            onProfileClick = {
                currentPage = AppPage.CREATE_NAME
            }
        )

        AppPage.HISTORY_DETAIL -> {
            val activeBill = savedBills.find { it.id == selectedHistoryBillId }
            if (activeBill != null) {
                HistoryDetailScreen(
                    bill = activeBill,
                    onBack = {
                        currentPage = AppPage.HISTORY
                    },
                    onTogglePaid = { participantId ->
                        patunganState.togglePaidStatus(activeBill.id, participantId)
                    },
                    onDeleteBill = {
                        patunganState.deleteBillFromHistory(activeBill.id)
                        selectedHistoryBillId = null
                        Toast.makeText(
                            context,
                            "Riwayat patungan dihapus.",
                            Toast.LENGTH_SHORT
                        ).show()
                        currentPage = AppPage.HISTORY
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    currentPage = AppPage.HISTORY
                }
            }
        }

        AppPage.SPLIT -> SplitScreen(
            onBack = {
                currentPage = AppPage.EDIT_MENU
            },
            onContinue = {
                currentPage = AppPage.SUMMARY
            }
        )

        AppPage.SUMMARY -> SummaryScreen(
            paymentStatuses = paymentStatuses,
            onStatusToggle = { name ->
                val newStatus = !(paymentStatuses[name] ?: false)

                paymentStatuses = paymentStatuses.toMutableMap().apply {
                    this[name] = newStatus
                }

                preferences.edit()
                    .putBoolean("payment_$name", newStatus)
                    .apply()
            },
            onBack = {
                currentPage = AppPage.HOME
            },
            onContinue = {
                Toast.makeText(
                    context,
                    "Status pembayaran berhasil diperbarui.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
}