package br.com.businessautochat.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Lançamento financeiro. Valores de quitação de veículos não são lançamentos financeiros. */
@Entity(
    tableName = "finance_entries",
    indices = [Index("type"), Index("status"), Index("createdAt"), Index("opportunityId"), Index("clientId")]
)
data class FinanceEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** receita, despesa ou comissao */
    val type: String,
    val description: String,
    val category: String = "Geral",
    val amount: Double,
    /** pendente ou pago */
    val status: String = "pendente",
    val dueAt: Long? = null,
    val paidAt: Long? = null,
    val opportunityId: Long? = null,
    val clientId: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
