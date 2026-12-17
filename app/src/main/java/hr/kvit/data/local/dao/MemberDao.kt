package hr.kvit.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import hr.kvit.data.local.entity.MemberEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Insert
    suspend fun insert(member: MemberEntity): Long

    @Insert
    suspend fun insertAll(members: List<MemberEntity>)

    @Update
    suspend fun update(member: MemberEntity)

    @Delete
    suspend fun delete(member: MemberEntity)

    @Query("SELECT * FROM members WHERE groupId = :groupId ORDER BY id")
    suspend fun getByGroup(groupId: Long): List<MemberEntity>

    @Query("SELECT * FROM members WHERE groupId = :groupId ORDER BY id")
    fun observeByGroup(groupId: Long): Flow<List<MemberEntity>>
}
