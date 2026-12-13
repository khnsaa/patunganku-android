package com.patunganku.app

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.patunganku.app.screens.*

private enum class AppPage {
    SPLASH,
    CREATE_NAME,
    HOME,
    SCAN,
    SPLIT,
    SUMMARY
}

@Composable
fun PatunganKuApp() {
    val context = LocalContext.current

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

    BackHandler(enabled = currentPage != AppPage.HOME) {
        currentPage = when (currentPage) {
            AppPage.CREATE_NAME -> AppPage.SPLASH
            AppPage.SCAN -> AppPage.HOME
            AppPage.SPLIT -> AppPage.HOME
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
            onScanClick = {
                currentPage = AppPage.SCAN
            },
            onCreateClick = {
                currentPage = AppPage.SPLIT
            },
            onSummaryClick = {
                currentPage = AppPage.SUMMARY
            }
        )

        AppPage.SCAN -> ScanStrukScreen(
            onBack = {
                currentPage = AppPage.HOME
            }
        )

        AppPage.SPLIT -> SplitScreen(
            onBack = {
                currentPage = AppPage.HOME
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
