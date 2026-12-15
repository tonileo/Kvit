package hr.kvit.data.repository

import hr.kvit.data.local.dao.ExpenseDao
import hr.kvit.data.local.entity.ExpenseEntity
import hr.kvit.data.local.entity.ExpenseShareEntity
import hr.kvit.data.local.relation.ExpenseWithShares
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val expenseDao: ExpenseDao) {
    fun observeByGroup(groupId: Long): Flow<List<ExpenseWithShares>> =
        expenseDao.observeByGroup(groupId)

    suspend fun getById(id: Long): ExpenseWithShares? = expenseDao.getById(id)

    suspend fun add(expense: ExpenseEntity, shares: List<ExpenseShareEntity>): Long =
        expenseDao.insertWithShares(expense, shares)

    suspend fun update(expense: ExpenseEntity, shares: List<ExpenseShareEntity>) =
        expenseDao.updateWithShares(expense, shares)

    suspend fun delete(expense: ExpenseEntity) = expenseDao.delete(expense)
}
