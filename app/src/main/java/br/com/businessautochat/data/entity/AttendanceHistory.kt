package br.com.businessautochat.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance_history",
    foreignKeys = [
        ForeignKey(
            entity = Client::class,
            parentColumns = ["id"],
            childColumns = ["clientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("clientId")]
)
data class AttendanceHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long,
    val type: String,           // "mensagem", "ligacao", "nota", "venda"
    val content: String,
    val direction: String = "out", // "in" ou "out"
    val status: String = "enviado", // enviado, entregue, lido, pendente, falha
    val createdAt: Long = System.currentTimeMillis()
)
