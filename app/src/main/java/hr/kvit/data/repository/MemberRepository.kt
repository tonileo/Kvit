package hr.kvit.data.repository

import android.database.sqlite.SQLiteConstraintException
import hr.kvit.data.local.dao.MemberDao
import hr.kvit.data.local.entity.MemberEntity
import kotlinx.coroutines.flow.Flow

class MemberRepository(private val memberDao: MemberDao) {
    fun observeByGroup(groupId: Long): Flow<List<MemberEntity>> = memberDao.observeByGroup(groupId)

    suspend fun add(groupId: Long, name: String): Long =
        memberDao.insert(MemberEntity(groupId = groupId, name = name))

    suspend fun rename(member: MemberEntity, newName: String) =
        memberDao.update(member.copy(name = newName))

    suspend fun remove(member: MemberEntity): Boolean =
        try {
            memberDao.delete(member)
            true
        } catch (e: SQLiteConstraintException) {
            false
        }
}
