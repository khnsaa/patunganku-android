package com.patunganku.app.state

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.patunganku.app.data.local.BillStorage
import com.patunganku.app.domain.model.Bill
import com.patunganku.app.domain.model.BillItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.UUID

class PatunganState(
    context: Context,
    private val scope: CoroutineScope
) {
    private val storage = BillStorage(context.applicationContext)

    // Aliran data riwayat patungan dari penyimpanan lokal
    val savedBillsFlow: Flow<List<Bill>> = storage.billsFlow

    // State sesi patungan yang sedang dibuat (Scan Struk / Input Manual -> Edit Menu -> Split)
    var draftTitle by mutableStateOf("Patungan Baru")
        private set

    var capturedImageUri by mutableStateOf<Uri?>(null)
        private set

    var isOcrLoading by mutableStateOf(false)
        private set

    var ocrErrorMessage by mutableStateOf<String?>(null)
        private set

    val draftItems = mutableStateListOf<BillItem>()

    val draftSubtotal: Double
        get() = draftItems.sumOf { it.price }

    fun resetDraft(title: String = "Patungan Baru") {
        draftTitle = title
        capturedImageUri = null
        isOcrLoading = false
        ocrErrorMessage = null
        draftItems.clear()
    }

    fun updateDraftTitle(newTitle: String) {
        draftTitle = newTitle
    }

    fun setImageUri(uri: Uri?) {
        capturedImageUri = uri
        ocrErrorMessage = null
    }

    fun setOcrProcessing(loading: Boolean) {
        isOcrLoading = loading
    }

    fun setOcrError(message: String?) {
        ocrErrorMessage = message
        isOcrLoading = false
    }

    fun setItemsFromOcr(items: List<BillItem>) {
        draftItems.clear()
        draftItems.addAll(items)
        isOcrLoading = false
        ocrErrorMessage = null
    }

    fun addManualItem(name: String, price: Double) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || price <= 0.0) return
        draftItems.add(
            BillItem(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                price = price
            )
        )
    }

    fun updateManualItem(id: String, name: String, price: Double) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || price <= 0.0) return
        val index = draftItems.indexOfFirst { it.id == id }
        if (index >= 0) {
            draftItems[index] = draftItems[index].copy(
                name = cleanName,
                price = price
            )
        }
    }

    fun removeManualItem(id: String) {
        draftItems.removeAll { it.id == id }
    }

    fun saveBillToHistory(bill: Bill) {
        scope.launch {
            storage.saveOrUpdateBill(bill)
        }
    }

    fun togglePaidStatus(billId: String, participantId: String) {
        scope.launch {
            storage.toggleParticipantPaid(billId, participantId)
        }
    }

    fun deleteBillFromHistory(billId: String) {
        scope.launch {
            storage.deleteBill(billId)
        }
    }
}

// Helper kalkulasi total bersih sebuah Bill untuk ditampilkan di Home & Riwayat
fun Bill.calculateGrandTotal(): Double {
    val subtotal = items.sumOf { it.price }
    val tax = subtotal * (taxPercent / 100.0)
    val service = subtotal * (serviceChargePercent / 100.0)
    return subtotal + tax + service
}

fun Bill.isAllPaid(): Boolean {
    return participants.isNotEmpty() && participants.all { it.isPaid }
}