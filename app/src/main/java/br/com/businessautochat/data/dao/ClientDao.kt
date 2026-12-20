package br.com.businessautochat.data.dao

import androidx.room.*
import br.com.businessautochat.data.entity.Client
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientDao {

    @Query("SELECT * FROM clients ORDER BY name ASC")
    fun getAll(): Flow<List<Client>>

    @Query("SELECT * FROM clients WHERE id = :id")
    suspend fun getById(id: Long): Client?

    @Query("""
        SELECT * FROM clients 
        WHERE name LIKE '%' || :query || '%' 
           OR phone LIKE '%' || :query || '%' 
           OR email LIKE '%' || :query || '%'
           OR tags LIKE '%' || :query || '%'
        ORDER BY name ASC
    """)
    fun search(query: String): Flow<List<Client>>

    @Query("SELECT * FROM clients WHERE segment = :segment ORDER BY name ASC")
    fun getBySegment(segment: String): Flow<List<Client>>

    @Query("SELECT * FROM clients WHERE tags LIKE '%' || :tag || '%' ORDER BY name ASC")
    fun getByTag(tag: String): Flow<List<Client>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(client: Client): Long

    @Update
    suspend fun update(client: Client)

    @Delete
    suspend fun delete(client: Client)

    @Query("DELETE FROM clients WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM clients")
    fun count(): Flow<Int>

    @Query("SELECT DISTINCT segment FROM clients ORDER BY segment")
    fun getAllSegments(): Flow<List<String>>
}
