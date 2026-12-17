package hr.kvit.data.repository

import androidx.room.withTransaction
import hr.kvit.data.local.AppDatabase
import hr.kvit.data.local.entity.GroupEntity
import hr.kvit.data.local.entity.MemberEntity
import hr.kvit.data.local.relation.GroupWithMemberCount
import kotlinx.coroutines.flow.Flow

class GroupRepository(private val db: AppDatabase) {
    private val groupDao = db.groupDao()
    private val memberDao = db.memberDao()

    fun observeAll(): Flow<List<GroupEntity>> = groupDao.observeAll()

    fun observeAllWithMemberCount(): Flow<List<GroupWithMemberCount>> = groupDao.observeAllWithMemberCount()

    fun observeById(id: Long): Flow<GroupEntity?> = groupDao.observeById(id)

    suspend fun createWithMembers(name: String, currency: String, memberNames: List<String>): Long =
        db.withTransaction {
            val groupId = groupDao.insert(
                GroupEntity(name = name, currency = currency, createdAt = System.currentTimeMillis()),
            )
            memberDao.insertAll(memberNames.map { MemberEntity(groupId = groupId, name = it) })
            groupId
        }

    suspend fun update(group: GroupEntity) = groupDao.update(group)

    suspend fun delete(group: GroupEntity) = groupDao.delete(group)
}
