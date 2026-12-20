package br.com.businessautochat.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Registro cronológico das ações realizadas em uma oportunidade. */
@Entity(
    tableName = "opportunity_history",
    indices = [Index(value = ["opportunityId"])]
)
data class OpportunityHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val opportunityId: Long,
    val eventType: String,
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)
