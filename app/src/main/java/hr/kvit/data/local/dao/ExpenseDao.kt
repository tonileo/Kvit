package hr.kvit.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import hr.kvit.data.local.entity.ExpenseEntity
import hr.kvit.data.local.entity.ExpenseShareEntity
import hr.kvit.data.local.relation.ExpenseWithShares
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ExpenseDao {
    @Insert
    protected abstract suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert
    protected abstract suspend fun insertShares(shares: List<ExpenseShareEntity>)

    @Update
    protected abstract suspend fun updateExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expense_shares WHERE expenseId = :expenseId")
    protected abstract suspend fun deleteShares(expenseId: Long)

    @Delete
    abstract suspend fun delete(expense: ExpenseEntity)

    @Transaction
    @Query("SELECT * FROM expenses WHERE groupId = :groupId ORDER BY date DESC, id DESC")
    abstract fun observeByGroup(groupId: Long): Flow<List<ExpenseWithShares>>

    @Transaction
    @Query("SELECT * FROM expenses WHERE id = :id")
    abstract suspend fun getById(id: Long): ExpenseWithShares?

    @Transaction
    open suspend fun insertWithShares(expense: ExpenseEntity, shares: List<ExpenseShareEntity>): Long {
        val id = insertExpense(expense)
        insertShares(shares.map { it.copy(expenseId = id) })
        return id
    }

    @Transaction
    open suspend fun updateWithShares(expense: ExpenseEntity, shares: List<ExpenseShareEntity>) {
        updateExpense(expense)
        deleteShares(expense.id)
        insertShares(shares.map { it.copy(expenseId = expense.id) })
    }
}
