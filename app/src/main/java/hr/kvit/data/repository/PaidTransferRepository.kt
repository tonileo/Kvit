package hr.kvit.data.repository

import hr.kvit.data.local.dao.PaidTransferDao
import hr.kvit.data.local.entity.PaidTransferEntity
import kotlinx.coroutines.flow.Flow

class PaidTransferRepository(private val dao: PaidTransferDao) {
    fun observeByGroup(groupId: Long): Flow<List<PaidTransferEntity>> = dao.observeByGroup(groupId)

    suspend fun setPaid(paid: PaidTransferEntity, isPaid: Boolean) {
        if (isPaid) {
            dao.insert(paid)
        } else {
            dao.deleteLatestMatching(paid.groupId, paid.fromMemberId, paid.toMemberId, paid.amountCents)
        }
    }
}
