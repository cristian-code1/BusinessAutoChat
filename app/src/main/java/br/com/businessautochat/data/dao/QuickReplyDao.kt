package br.com.businessautochat.data.dao

import androidx.room.*
import br.com.businessautochat.data.entity.QuickReply
import kotlinx.coroutines.flow.Flow

@Dao
interface QuickReplyDao {

    @Query("SELECT * FROM quick_replies ORDER BY title ASC")
    fun getAll(): Flow<List<QuickReply>>

    @Query("SELECT * FROM quick_replies WHERE id = :id")
    suspend fun getById(id: Long): QuickReply?

    @Query("SELECT * FROM quick_replies WHERE keyword = :keyword LIMIT 1")
    suspend fun findByKeyword(keyword: String): QuickReply?

    @Query("SELECT * FROM quick_replies WHERE isWelcome = 1 LIMIT 1")
    suspend fun getWelcome(): QuickReply?

    @Query("SELECT * FROM quick_replies WHERE isAway = 1 LIMIT 1")
    suspend fun getAway(): QuickReply?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reply: QuickReply): Long

    @Update
    suspend fun update(reply: QuickReply)

    @Delete
    suspend fun delete(reply: QuickReply)

    @Query("SELECT COUNT(*) FROM quick_replies")
    fun count(): Flow<Int>
}
