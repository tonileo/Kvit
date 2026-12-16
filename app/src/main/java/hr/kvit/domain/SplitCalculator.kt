package hr.kvit.domain

fun splitEqually(
    amountCents: Long,
    memberIds: List<Long>,
    payerId: Long
): Map<Long, Long> {
    require(amountCents >= 0) { "Iznos ne smije biti negativan" }
    require(memberIds.isNotEmpty()) { "Potreban je barem jedan član" }
    require(memberIds.distinct().size == memberIds.size) { "Članovi se ne smiju ponavljati" }

    val count = memberIds.size
    val baseShare = amountCents / count
    val remainder = amountCents % count
    val remainderReceiver = if (payerId in memberIds) payerId else memberIds.first()

    return memberIds.associateWith { id ->
        if (id == remainderReceiver) baseShare + remainder else baseShare
    }
}

fun isValidManualSplit(
    amountCents: Long,
    shares: Map<Long, Long>
): Boolean =
    amountCents >= 0 &&
        shares.isNotEmpty() &&
        shares.values.all { it >= 0 } &&
        shares.values.sum() == amountCents
