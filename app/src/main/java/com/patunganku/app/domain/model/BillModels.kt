package com.patunganku.app.domain.model

data class Participant(
    val id: String,
    val name: String,
    val isPaid: Boolean = false
)

data class BillItem(
    val id: String,
    val name: String,
    val price: Double,
    val assignedParticipantIds: List<String> = emptyList()
)

data class Bill(
    val id: String,
    val title: String,
    val dateTime: String,
    val participants: List<Participant>,
    val items: List<BillItem>,
    val isEqualSplit: Boolean = false,
    val taxPercent: Double = 0.0,
    val serviceChargePercent: Double = 0.0
)

data class PersonSummary(
    val participant: Participant,
    val itemsSubtotal: Double,
    val taxAndServiceShare: Double,
    val totalAmount: Double
)