package br.com.businessautochat.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.com.businessautochat.data.entity.Opportunity
import kotlinx.coroutines.flow.Flow

/** Resumo agregado para o painel comercial. */
data class OpportunityStageCount(
    val status: String,
    val quantity: Int
)

@Dao
interface OpportunityDao {
    @Query("SELECT * FROM opportunities ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<Opportunity>>

    @Query("SELECT * FROM opportunities WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Opportunity?

    @Query("""SELECT * FROM opportunities
        WHERE vehicle LIKE '%' || :query || '%'
           OR modelYear LIKE '%' || :query || '%'
           OR lender LIKE '%' || :query || '%'
           OR ownerName LIKE '%' || :query || '%'
           OR ownerPhone LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC""")
    fun search(query: String): Flow<List<Opportunity>>

    @Query("SELECT COUNT(*) FROM opportunities")
    fun countAll(): Flow<Int>

    @Query("SELECT COUNT(*) FROM opportunities WHERE status = 'convertida'")
    fun countConverted(): Flow<Int>

    /** Soma somente oportunidades ainda em andamento; não representa receita ou lucro. */
    @Query("SELECT COALESCE(SUM(settlementAmount), 0.0) FROM opportunities WHERE status NOT IN ('convertida', 'perdida')")
    fun activeSettlementTotal(): Flow<Double>

    @Query("SELECT status, COUNT(*) AS quantity FROM opportunities GROUP BY status ORDER BY status")
    fun countByStatus(): Flow<List<OpportunityStageCount>>

    @Insert
    suspend fun insert(item: Opportunity): Long

    @Update
    suspend fun update(item: Opportunity)

    @Delete
    suspend fun delete(item: Opportunity)
}
