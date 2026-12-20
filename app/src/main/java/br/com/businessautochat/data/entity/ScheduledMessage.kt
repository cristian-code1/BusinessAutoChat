package br.com.businessautochat.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scheduled_messages")
data class ScheduledMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long? = null,
    val phone: String = "",
    val body: String,
    val scheduledAt: Long,
    val status: String = "pendente", // pendente, enviado, falha, cancelado
    val type: String = "manual",     // manual, followup, postsale, reminder
    val createdAt: Long = System.currentTimeMillis()
)
