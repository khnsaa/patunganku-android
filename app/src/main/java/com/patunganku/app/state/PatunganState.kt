package com.patunganku.app.state

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.patunganku.app.data.local.BillStorage
import com.patunganku.app.domain.model.Bill
import com.patunganku.app.domain.model.BillItem
import com.patunganku.app.domain.model.Participant
import com.patunganku.app.domain.model.PersonSummary
import com.patunganku.app.domain.model.SplitCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class PatunganState(
    context: Context,
    private val scope: CoroutineScope
) {
    private val storage = BillStorage(context)

    val savedBillsFlow: StateFlow<List<Bill>> = storage.billsFlow
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var draftTitle by mutableStateOf("")
        private set

    var draftParticipants by mutableStateOf<List<Participant>>(emptyList())
        private set

    var draftItems by mutableStateOf<List<BillItem>>(emptyList())
        private set

    var isEqualSplit by mutableStateOf(true)
        private set

    var taxPercent by mutableDoubleStateOf(0.0)
        private set

    var serviceChargePercent by mutableDoubleStateOf(0.0)
        private set

    var capturedImageUri by mutableStateOf<Uri?>(null)
        private set

    var isOcrLoading by mutableStateOf(false)
        private set

    var ocrErrorMessage by mutableStateOf<String?>(null)
        private set

    val draftSubtotal: Double
        get() = draftItems.sumOf { it.price }

    val draftTaxAndServiceNominal: Double
        get() = draftSubtotal * ((taxPercent + serviceChargePercent) / 100.0)

    val draftGrandTotal: Double
        get() = draftSubtotal + draftTaxAndServiceNominal

    val draftSummaries: List<PersonSummary>
        get() = SplitCalculator.calculateSummaries(
            participants = draftParticipants,
            items = draftItems,
            isEqualSplit = isEqualSplit,
            taxPercent = taxPercent,
            serviceChargePercent = serviceChargePercent
        )

    fun resetDraft(defaultTitle: String = "") {
        draftTitle = defaultTitle
        draftParticipants = emptyList()
        draftItems = emptyList()
        isEqualSplit = true
        taxPercent = 0.0
        serviceChargePercent = 0.0
        capturedImageUri = null
        isOcrLoading = false
        ocrErrorMessage = null
    }

    fun updateTitle(title: String) {
        draftTitle = title
    }

    fun setImageUri(uri: Uri?) {
        capturedImageUri = uri
    }

    fun setOcrProcessing(loading: Boolean) {
        isOcrLoading = loading
        if (loading) ocrErrorMessage = null
    }

    fun setItemsFromOcr(items: List<BillItem>) {
        draftItems = items
        isOcrLoading = false
        ocrErrorMessage = null
    }

    fun setOcrError(message: String?) {
        ocrErrorMessage = message
        isOcrLoading = false
    }

    fun addParticipant(rawName: String) {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) return
        val newMember = Participant(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            isPaid = false
        )
        draftParticipants = draftParticipants + newMember
    }

    fun removeParticipant(participantId: String) {
        draftParticipants = draftParticipants.filterNot { it.id == participantId }
        draftItems = draftItems.map { item ->
            item.copy(assignedParticipantIds = item.assignedParticipantIds.filterNot { it == participantId })
        }
    }

    fun addManualItem(name: String, price: Double) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || price <= 0.0) return
        val newItem = BillItem(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            price = price,
            assignedParticipantIds = emptyList()
        )
        draftItems = draftItems + newItem
    }

    fun updateManualItem(itemId: String, name: String, price: Double) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || price <= 0.0) return
        draftItems = draftItems.map { item ->
            if (item.id == itemId) item.copy(name = cleanName, price = price) else item
        }
    }

    fun removeManualItem(itemId: String) {
        draftItems = draftItems.filterNot { it.id == itemId }
    }

    fun toggleItemParticipant(itemId: String, participantId: String) {
        draftItems = draftItems.map { item ->
            if (item.id != itemId) {
                item
            } else {
                val updatedAssignees = if (participantId in item.assignedParticipantIds) {
                    item.assignedParticipantIds - participantId
                } else {
                    item.assignedParticipantIds + participantId
                }
                item.copy(assignedParticipantIds = updatedAssignees)
            }
        }
    }

    fun updateEqualSplit(equal: Boolean) {
        isEqualSplit = equal
    }

    fun updateTaxAndService(tax: Double, service: Double) {
        taxPercent = tax.coerceAtLeast(0.0)
        serviceChargePercent = service.coerceAtLeast(0.0)
    }

    fun buildCurrentBill(): Bill {
        val dateStr = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date())
        return Bill(
            id = UUID.randomUUID().toString(),
            title = draftTitle.trim().ifBlank { "Patungan Baru" },
            dateTime = dateStr,
            participants = draftParticipants,
            items = draftItems,
            isEqualSplit = isEqualSplit,
            taxPercent = taxPercent,
            serviceChargePercent = serviceChargePercent
        )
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

    fun saveBillToHistory(bill: Bill) {
        scope.launch {
            storage.saveOrUpdateBill(bill)
        }
    }
}

fun Bill.calculateGrandTotal(): Double {
    val itemsSum = items.sumOf { it.price }
    return itemsSum * (1.0 + (taxPercent + serviceChargePercent) / 100.0)
}

fun Bill.isAllPaid(): Boolean {
    return participants.all { it.isPaid }
}