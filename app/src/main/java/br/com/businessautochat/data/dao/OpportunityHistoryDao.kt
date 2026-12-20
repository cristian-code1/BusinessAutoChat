package br.com.businessautochat.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import br.com.businessautochat.data.entity.OpportunityHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface OpportunityHistoryDao {
    @Query("SELECT * FROM opportunity_history WHERE opportunityId = :opportunityId ORDER BY createdAt DESC")
    fun getForOpportunity(opportunityId: Long): Flow<List<OpportunityHistory>>

    @Query("DELETE FROM opportunity_history WHERE opportunityId = :opportunityId")
    suspend fun deleteForOpportunity(opportunityId: Long)

    @Insert
    suspend fun insert(item: OpportunityHistory): Long
}
