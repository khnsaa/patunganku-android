package com.patunganku.app.domain.model

object SplitCalculator {

    fun calculateSummaries(
        participants: List<Participant>,
        items: List<BillItem>,
        isEqualSplit: Boolean,
        taxPercent: Double,
        serviceChargePercent: Double
    ): List<PersonSummary> {
        if (participants.isEmpty()) return emptyList()

        val safeTax = taxPercent.coerceAtLeast(0.0)
        val safeService = serviceChargePercent.coerceAtLeast(0.0)
        val totalItemsPrice = items.sumOf { it.price.coerceAtLeast(0.0) }

        val totalTax = totalItemsPrice * (safeTax / 100.0)
        val totalService = totalItemsPrice * (safeService / 100.0)
        val totalTaxAndService = totalTax + totalService

        if (isEqualSplit) {
            val count = participants.size.toDouble()
            val equalSubtotal = totalItemsPrice / count
            val equalTaxService = totalTaxAndService / count
            val equalTotal = equalSubtotal + equalTaxService

            return participants.map { participant ->
                PersonSummary(
                    participant = participant,
                    itemsSubtotal = equalSubtotal,
                    taxAndServiceShare = equalTaxService,
                    totalAmount = equalTotal
                )
            }
        }

        val subtotalsByParticipantId = participants.associate { it.id to 0.0 }.toMutableMap()

        items.forEach { item ->
            val cleanPrice = item.price.coerceAtLeast(0.0)
            val validAssignees = item.assignedParticipantIds
                .distinct()
                .filter { id -> subtotalsByParticipantId.containsKey(id) }

            if (validAssignees.isNotEmpty()) {
                val sharePerPerson = cleanPrice / validAssignees.size
                validAssignees.forEach { id ->
                    subtotalsByParticipantId[id] = (subtotalsByParticipantId[id] ?: 0.0) + sharePerPerson
                }
            }
        }

        val assignedSubtotalSum = subtotalsByParticipantId.values.sum()

        return participants.map { participant ->
            val memberSubtotal = subtotalsByParticipantId[participant.id] ?: 0.0
            val shareRatio = if (assignedSubtotalSum > 0.0) {
                memberSubtotal / assignedSubtotalSum
            } else {
                1.0 / participants.size
            }

            val memberTaxService = totalTaxAndService * shareRatio
            val memberTotal = memberSubtotal + memberTaxService

            PersonSummary(
                participant = participant,
                itemsSubtotal = memberSubtotal,
                taxAndServiceShare = memberTaxService,
                totalAmount = memberTotal
            )
        }
    }

    fun calculateFromBill(bill: Bill): List<PersonSummary> {
        return calculateSummaries(
            participants = bill.participants,
            items = bill.items,
            isEqualSplit = bill.isEqualSplit,
            taxPercent = bill.taxPercent,
            serviceChargePercent = bill.serviceChargePercent
        )
    }
}