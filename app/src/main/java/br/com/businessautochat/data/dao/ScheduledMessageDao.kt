package br.com.businessautochat.data.dao

import androidx.room.*
import br.com.businessautochat.data.entity.ScheduledMessage
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduledMessageDao {

    @Query("SELECT * FROM scheduled_messages ORDER BY scheduledAt ASC")
    fun getAll(): Flow<List<ScheduledMessage>>

    @Query("SELECT * FROM scheduled_messages WHERE status = 'pendente' AND scheduledAt <= :now ORDER BY scheduledAt ASC")
    suspend fun getDue(now: Long): List<ScheduledMessage>

    @Query("SELECT * FROM scheduled_messages WHERE status = 'pendente' ORDER BY scheduledAt ASC")
    fun getPending(): Flow<List<ScheduledMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(msg: ScheduledMessage): Long

    @Update
    suspend fun update(msg: ScheduledMessage)

    @Delete
    suspend fun delete(msg: ScheduledMessage)

    @Query("SELECT COUNT(*) FROM scheduled_messages WHERE status = 'pendente'")
    fun countPending(): Flow<Int>
}
