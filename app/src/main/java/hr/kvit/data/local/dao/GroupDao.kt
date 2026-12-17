package hr.kvit.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import hr.kvit.data.local.entity.GroupEntity
import hr.kvit.data.local.relation.GroupWithMemberCount
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupDao {
    @Insert
    suspend fun insert(group: GroupEntity): Long

    @Update
    suspend fun update(group: GroupEntity)

    @Delete
    suspend fun delete(group: GroupEntity)

    @Query("DELETE FROM `groups` WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM `groups` ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<GroupEntity>>

    @Query(
        """
        SELECT g.id, g.name, g.currency, COUNT(m.id) AS memberCount
        FROM `groups` g LEFT JOIN members m ON m.groupId = g.id
        GROUP BY g.id
        ORDER BY g.createdAt DESC
        """
    )
    fun observeAllWithMemberCount(): Flow<List<GroupWithMemberCount>>

    @Query("SELECT * FROM `groups` WHERE id = :id")
    suspend fun getById(id: Long): GroupEntity?

    @Query("SELECT * FROM `groups` WHERE id = :id")
    fun observeById(id: Long): Flow<GroupEntity?>
}
