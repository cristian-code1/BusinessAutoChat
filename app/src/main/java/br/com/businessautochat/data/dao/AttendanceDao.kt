package br.com.businessautochat.data.dao

import androidx.room.*
import br.com.businessautochat.data.entity.AttendanceHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {

    @Query("SELECT * FROM attendance_history WHERE clientId = :clientId ORDER BY createdAt DESC")
    fun getByClient(clientId: Long): Flow<List<AttendanceHistory>>

    @Query("SELECT * FROM attendance_history ORDER BY createdAt DESC LIMIT :limit")
    fun getRecent(limit: Int = 50): Flow<List<AttendanceHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: AttendanceHistory): Long

    @Update
    suspend fun update(history: AttendanceHistory)

    @Delete
    suspend fun delete(history: AttendanceHistory)

    @Query("SELECT COUNT(*) FROM attendance_history WHERE status = 'pendente'")
    fun countPending(): Flow<Int>
}
