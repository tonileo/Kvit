package hr.kvit.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import hr.kvit.data.local.entity.PaidTransferEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaidTransferDao {
    @Insert
    suspend fun insert(paid: PaidTransferEntity)

    @Query("DELETE FROM paid_transfers WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM paid_transfers WHERE groupId = :groupId ORDER BY createdAt DESC, id DESC")
    fun observeByGroup(groupId: Long): Flow<List<PaidTransferEntity>>
}
