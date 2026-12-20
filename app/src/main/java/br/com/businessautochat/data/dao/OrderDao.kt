package br.com.businessautochat.data.dao

import androidx.room.*
import br.com.businessautochat.data.entity.Order
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE clientId = :clientId ORDER BY createdAt DESC")
    fun getByClient(clientId: Long): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE status = :status ORDER BY createdAt DESC")
    fun getByStatus(status: String): Flow<List<Order>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: Order): Long

    @Update
    suspend fun update(order: Order)

    @Delete
    suspend fun delete(order: Order)

    @Query("SELECT COUNT(*) FROM orders WHERE status = 'pago' OR status = 'enviado'")
    fun countSales(): Flow<Int>

    @Query("SELECT COUNT(*) FROM orders")
    fun countAll(): Flow<Int>
}
