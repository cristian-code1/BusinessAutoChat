package br.com.businessautochat.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.com.businessautochat.data.entity.FinanceEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    @Query("SELECT * FROM finance_entries ORDER BY CASE WHEN status = 'pendente' THEN 0 ELSE 1 END, COALESCE(dueAt, createdAt) ASC")
    fun getAll(): Flow<List<FinanceEntry>>

    @Query("SELECT * FROM finance_entries WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FinanceEntry?

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM finance_entries WHERE type IN ('receita','comissao') AND status = 'pago'")
    fun receivedTotal(): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM finance_entries WHERE type = 'despesa' AND status = 'pago'")
    fun paidExpensesTotal(): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM finance_entries WHERE type IN ('receita','comissao') AND status = 'pendente'")
    fun pendingReceivablesTotal(): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM finance_entries WHERE type = 'despesa' AND status = 'pendente'")
    fun pendingExpensesTotal(): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM finance_entries WHERE type IN ('receita','comissao') AND status = 'pago' AND paidAt >= :startAt AND paidAt < :endAt")
    fun receivedBetween(startAt: Long, endAt: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM finance_entries WHERE type = 'despesa' AND status = 'pago' AND paidAt >= :startAt AND paidAt < :endAt")
    fun expensesBetween(startAt: Long, endAt: Long): Flow<Double>

    @Insert
    suspend fun insert(entry: FinanceEntry): Long

    @Update
    suspend fun update(entry: FinanceEntry)

    @Delete
    suspend fun delete(entry: FinanceEntry)
}
